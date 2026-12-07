package contacts.api;

import contacts.domain.Contact;
import contacts.domain.DuplicateSuggestion;
import contacts.service.ContactService;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Explainable duplicate suggestions, and the user's two ways of resolving them. */
@RestController
@RequestMapping("/api/duplicates")
public class DuplicateController {

    private final ContactService service;

    public DuplicateController(ContactService service) {
        this.service = service;
    }

    @GetMapping
    public List<DuplicateSuggestion> suggestions() {
        return service.duplicates();
    }

    @PostMapping("/dismiss")
    public ResponseEntity<Void> dismiss(@Valid @RequestBody DismissRequest request) {
        service.dismiss(request.getFirstId(), request.getSecondId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/merge")
    public Contact merge(@Valid @RequestBody MergeRequest request) {
        return service.merge(request.getKeepId(), request.getRemoveId(), request.getContact().toDraft());
    }
}
