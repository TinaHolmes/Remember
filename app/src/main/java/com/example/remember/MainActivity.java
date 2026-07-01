package com.example.remember;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.remember.fragments.MazeGameFragment;import com.example.remember.fragments.PersonalCenterFragment;
import com.example.remember.fragments.ProfileFragment;
import com.example.remember.fragments.RecordEntryFragment;
import com.example.remember.fragments.StatsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private Fragment homeFragment;
    private Fragment statFragment;
    private Fragment settingFragment;
    private Fragment personalCenterFragment;
    private Fragment currentFragment;
    private Fragment gameFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        homeFragment           = new StatsFragment();
        statFragment           = new RecordEntryFragment();
        settingFragment        = new ProfileFragment();
        personalCenterFragment = new PersonalCenterFragment();

        gameFragment = new MazeGameFragment();

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .add(R.id.container, homeFragment,           "home")
                    .add(R.id.container, statFragment,           "stat")
                    .add(R.id.container, settingFragment,        "setting")
                    .add(R.id.container, personalCenterFragment, "personal")
                    .add(R.id.container, gameFragment, "game")
                    .hide(statFragment)
                    .hide(settingFragment)
                    .hide(personalCenterFragment)
                    .hide(gameFragment)
                    .commit();
            currentFragment = homeFragment;
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                switchFragment(homeFragment);
            } else if (id == R.id.nav_record) {
                switchFragment(statFragment);
            } else if (id == R.id.nav_stats) {
                switchFragment(settingFragment);
            } else if (id == R.id.nav_personal) {
                switchFragment(personalCenterFragment);
            }
            else if (id == R.id.nav_game) {
                switchFragment(gameFragment);
            }
            else {
                return false;
            }
            return true;
        });

        bottomNav.setSelectedItemId(R.id.nav_home);
    }

    private void switchFragment(Fragment target) {
        if (target == currentFragment) return;
        getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);

        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        transaction.hide(currentFragment);
        transaction.show(target);
        transaction.commit();
        currentFragment = target;
    }
}