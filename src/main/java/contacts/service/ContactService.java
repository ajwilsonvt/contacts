package contacts.service;

import contacts.data.ContactRepository;
import contacts.data.DismissalRepository;
import contacts.domain.Contact;
import contacts.domain.ContactDraft;
import contacts.domain.ContactPair;
import contacts.domain.DuplicateDetector;
import contacts.domain.DuplicateSuggestion;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Contact use cases. Controllers translate HTTP; rules live in contacts.domain. */
@Service
public class ContactService {

    private final ContactRepository contacts;
    private final DismissalRepository dismissals;
    private final DuplicateDetector detector = new DuplicateDetector();

    public ContactService(ContactRepository contacts, DismissalRepository dismissals) {
        this.contacts = contacts;
        this.dismissals = dismissals;
    }

    public List<Contact> list(String query) {
        return query == null || query.trim().isEmpty() ? contacts.findAll() : contacts.search(query.trim());
    }

    public Contact get(long id) {
        Contact contact = contacts.findById(id);
        if (contact == null) {
            throw new NotFoundException(id);
        }
        return contact;
    }

    @Transactional
    public Contact create(ContactDraft draft) {
        return contacts.findById(contacts.insert(draft));
    }

    @Transactional
    public Contact update(long id, ContactDraft draft) {
        if (!contacts.update(id, draft)) {
            throw new NotFoundException(id);
        }
        return contacts.findById(id);
    }

    @Transactional
    public void delete(long id) {
        if (!contacts.delete(id)) {
            throw new NotFoundException(id);
        }
    }

    @Transactional(readOnly = true)
    public List<DuplicateSuggestion> duplicates() {
        return detector.find(contacts.findAll(), dismissals.findAll());
    }

    /** Records that two contacts are different people so they are no longer suggested. */
    @Transactional
    public void dismiss(long a, long b) {
        ContactPair pair = ContactPair.of(a, b);
        get(pair.getFirst());
        get(pair.getSecond());
        dismissals.add(pair);
    }

    /**
     * Applies the field values the user chose to the kept contact and deletes
     * the other, atomically. Nothing is merged without an explicit request.
     */
    @Transactional
    public Contact merge(long keepId, long removeId, ContactDraft merged) {
        ContactPair.of(keepId, removeId);
        get(removeId);
        Contact kept = update(keepId, merged);
        contacts.delete(removeId);
        return kept;
    }
}
