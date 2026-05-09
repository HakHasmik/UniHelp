package hasmik.hakobyan.unihelp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import hasmik.hakobyan.unihelp.TestFragments.Test1Fragment;
import hasmik.hakobyan.unihelp.TestFragments.Test2Fragment;
import hasmik.hakobyan.unihelp.TestFragments.Test3Fragment;
import hasmik.hakobyan.unihelp.TestFragments.Test4Fragment;

public class ViewPagerTestAdapter extends FragmentStateAdapter {
    int size;

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new Test1Fragment();
            case 1:
                return new Test3Fragment();
            case 2:
                return new Test4Fragment();
            default:
                return new Test1Fragment();
        }

    }

    public ViewPagerTestAdapter(@NonNull FragmentActivity fragmentActivity, int size) {
        super(fragmentActivity);
        this.size = size;

    }

    @Override
    public int getItemCount() {
        return size;
    }
}
