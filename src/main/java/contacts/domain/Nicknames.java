package contacts.domain;

import java.util.HashMap;
import java.util.Map;

/** A small table of common English nicknames and the formal name each stands for. */
final class Nicknames {

    private static final Map<String, String> FORMAL = new HashMap<>();

    static {
        add("robert", "bob", "bobby", "rob", "robbie");
        add("william", "bill", "billy", "will", "liam");
        add("richard", "rick", "ricky", "dick", "rich");
        add("james", "jim", "jimmy", "jamie");
        add("john", "jack", "johnny");
        add("michael", "mike", "mikey");
        add("elizabeth", "liz", "beth", "betty", "lizzie", "eliza");
        add("katherine", "kate", "katie", "kathy", "kat");
        add("margaret", "maggie", "peggy", "meg");
        add("jennifer", "jen", "jenny");
        add("daniel", "dan", "danny");
        add("joseph", "joe", "joey");
        add("thomas", "tom", "tommy");
        add("christopher", "chris");
        add("alexander", "alex");
        add("anthony", "tony");
        add("samuel", "sam");
        add("benjamin", "ben");
        add("nicholas", "nick");
        add("matthew", "matt");
        add("patricia", "pat", "patty", "trish");
        add("susan", "sue", "susie");
        add("rebecca", "becky");
        add("deborah", "deb", "debbie");
    }

    private Nicknames() {
    }

    private static void add(String formal, String... nicknames) {
        for (String nickname : nicknames) {
            FORMAL.put(nickname, formal);
        }
    }

    static String formal(String token) {
        String formal = FORMAL.get(token);
        return formal == null ? token : formal;
    }
}
