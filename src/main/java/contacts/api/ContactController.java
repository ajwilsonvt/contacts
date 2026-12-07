package contacts.api;

import contacts.domain.Contact;
import contacts.service.ContactService;
import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** CRUD and search for contacts. */
@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    private final ContactService service;

    public ContactController(ContactService service) {
        this.service = service;
    }

    @GetMapping
    public List<Contact> list(@RequestParam(name = "q", required = false) String query) {
        return service.list(query);
    }

    @GetMapping("/{id}")
    public Contact get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<Contact> create(@Valid @RequestBody ContactRequest request) {
        Contact created = service.create(request.toDraft());
        return ResponseEntity.created(URI.create("/api/contacts/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public Contact update(@PathVariable long id, @Valid @RequestBody ContactRequest request) {
        return service.update(id, request.toDraft());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
