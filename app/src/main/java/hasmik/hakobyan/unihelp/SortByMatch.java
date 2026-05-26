package hasmik.hakobyan.unihelp;

import java.util.Comparator;

public class SortByMatch implements Comparator<University> {

    @Override
    public int compare(University o1, University o2) {
        return Integer.compare(o2.getMatch(), o1.getMatch());
    }
}