package com.example.wpqkf;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.tabs.TabLayout;
import androidx.viewpager2.widget.ViewPager2;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.fragment.app.Fragment;
import com.google.android.material.tabs.TabLayoutMediator;

public class lec_page_test01 extends AppCompatActivity {

    private ViewPager2 viewPager2;
    private TabLayout tabLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lec_page_test01);

        viewPager2 = findViewById(R.id.view_pager); // 레이아웃 파일에서 ViewPager2의 ID를 확인하고 맞게 수정하세요.
        tabLayout = findViewById(R.id.tabs); // 레이아웃 파일에서 TabLayout의 ID를 확인하고 맞게 수정하세요.

        viewPager2.setAdapter(new ViewPagerAdapter(this));

        // TabLayout과 ViewPager2를 연동합니다.
        new TabLayoutMediator(tabLayout, viewPager2, (tab, position) -> {
            // 여기서 각 탭의 제목을 설정할 수 있습니다.
            // 예를 들어:
            switch (position) {
                case 0:
                    tab.setText("1학년");
                    break;
                case 1:
                    tab.setText("2학년");
                    break;
                case 2:
                    tab.setText("3학년");
                    break;
                case 3:
                    tab.setText("4학년");
                    break;
            }
        }).attach();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            WindowInsetsCompat.Type systemBars = null;
            Insets systemBarsInsets = insets.getInsets(systemBars.systemBars());
            v.setPadding(systemBarsInsets.left, systemBarsInsets.top, systemBarsInsets.right, systemBarsInsets.bottom);
            return insets;
        });
    }

    public static class ViewPagerAdapter extends FragmentStateAdapter {
        public ViewPagerAdapter(AppCompatActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new FirstFragment();
                case 1:
                    return new SecondFragment();
                case 2:
                    return new Fragment_third();
                case 3:
                    return new Fragment_fourth();
                default:
                    return new FirstFragment();
            }
        }

        @Override
        public int getItemCount() {
            return 4; // 예시로 2개의 탭이 있다고 가정
        }
    }

}
