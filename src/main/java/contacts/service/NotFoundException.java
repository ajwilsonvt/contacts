package contacts.service;

/** The requested contact does not exist. */
public class NotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(long id) {
        super("No contact with id " + id);
    }
}
