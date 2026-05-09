package hasmik.hakobyan.unihelp;

import java.util.Comparator;

public class SortByDate implements Comparator<ForumPost> {

    @Override
    public int compare(ForumPost o1, ForumPost o2) {
        return Long.compare(o1.timestamp, o2.timestamp);
    }

}