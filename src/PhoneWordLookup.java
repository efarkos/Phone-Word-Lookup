import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;

public class PhoneWordLookup {
    public static void main (String[] args) throws FileNotFoundException {
        SuffixTree dictionary = new SuffixTree ("dictionary.txt");
        System.out.println ("Phone Word Lookup");
        System.out.print ("Enter a number: ");
        try (Scanner fromKey = new Scanner (System.in)) {
            int num = fromKey.nextInt ();
            
            for (String s: dictionary.wordLookup (num)) {
                System.out.println (s);
            }
        }
    }
}

class SuffixTree {
    private static final char[][] NUMTOCHAR = {
        {},                     // 0
        {},                     // 1
        {'A', 'B', 'C'},        // 2
        {'D', 'E', 'F'},        // 3
        {'G', 'H', 'I'},        // 4
        {'J', 'K', 'L'},        // 5
        {'M', 'N', 'O'},        // 6
        {'P', 'Q', 'R', 'S'},   // 7
        {'T', 'U', 'V'},        // 8
        {'W', 'X', 'Y', 'Z'},   // 9
    };

    private final Node root;

    public SuffixTree (String fileName) throws FileNotFoundException {
        try (Scanner fromFile = new Scanner (new File (fileName))) {
            root = new Node ();
            
            while (fromFile.hasNextLine ()) {
                String temp = fromFile.nextLine ();
                this.insert (temp);
            }
        }
    }

    public final boolean insert (String s) {
        return root.insert (new StringBuilder (s));
    }

    public List<String> wordLookup (int n) {
        List<String> result = new LinkedList<> ();

        if (n >= 0) {
            root.wordLookup (n, result, new StringBuilder ());
        }

        return result;
    }

    private final class Node {
        private final HashMap<Character, Node> leafs;

        public Node () {
            leafs = new HashMap<> ();
        }

        public boolean insert (StringBuilder sb) {
            int len = sb.length ();

            if (len > 0) {
                char c = sb.charAt (--len);

                if (!leafs.containsKey (c)) {
                    leafs.put (c, new Node ());
                }

                return leafs.get (c).insert (sb.deleteCharAt (len));
            } else if (leafs.containsKey ('\0')) {
                return false;
            } else {
                leafs.put ('\0', new Node ());
                return true;
            }
        }

        public void wordLookup (int n, List<String> result, StringBuilder sb) {
            if (n == 0) {
                if (leafs.containsKey ('\0')) {
                    result.add (sb.toString ());
                }
            } else {
                for (char c: numToChars (n % 10)) {
                    if (leafs.containsKey (c)) {
                        sb.insert (0, c);
                        leafs.get (c).wordLookup (n / 10, result, sb);
                        sb.deleteCharAt (0);
                    }
                }
            }
        }

        public static char[] numToChars (int d) {
            return NUMTOCHAR[d];
        }
    }
}
