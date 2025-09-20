package com.android.lostandfound.home;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.android.lostandfound.R;
import com.android.lostandfound.addItem.AddItemActivity;
import com.android.lostandfound.base.BaseActivity;
import com.android.lostandfound.pojo.Item;
import com.android.lostandfound.user.LoginActivity;
import com.android.lostandfound.user.UserProfileActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class HomeActivity extends BaseActivity implements ActionBar.TabListener, ViewPager.OnPageChangeListener, View.OnClickListener {

    ViewPager vpItems;
    ListView lvLost, lvFound;
    ActionBar actionBar;
    FloatingActionButton fabAddLost, fabAddFound;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        showToast("Welcome " + getData("name"));
        vpItems = findViewById(R.id.vpItems);
        lvLost = findViewById(R.id.lvLost);
        lvFound = findViewById(R.id.lvFound);
        fabAddFound = findViewById(R.id.fabAddFound);
        fabAddLost = findViewById(R.id.fabAddLost);
        vpItems.setOffscreenPageLimit(vpItems.getChildCount() - 1);

        ViewPagerAdapter viewPagerAdapter = new ViewPagerAdapter();
        vpItems.setAdapter(viewPagerAdapter);

        actionBar = getSupportActionBar();
        actionBar.setTitle("Items List");
        actionBar.setNavigationMode(ActionBar.NAVIGATION_MODE_TABS);
        actionBar.addTab(actionBar.newTab().setText("Lost").setTabListener(this));
        actionBar.addTab(actionBar.newTab().setText("Found").setTabListener(this));
        vpItems.setOnPageChangeListener(this);

        fabAddFound.setOnClickListener(this);
        fabAddLost.setOnClickListener(this);

        checkNetworkAndCall(() -> {
            getItems(drFoundItems, lvFound);
            getItems(drLostItems, lvLost);
        }, true);
    }

    private void getItems(DatabaseReference databaseReference, ListView listView) {
        showProgressDialog();
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                ArrayList<Item> listItems = new ArrayList();
                for (DataSnapshot dataSnapshot1 : dataSnapshot.getChildren()) {
                    Item item = dataSnapshot1.getValue(Item.class);
                    listItems.add(item);
                }
                dismissProgressDialog();
                listView.setAdapter(new CustomAdapter(listItems, listView));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                dismissProgressDialog();
                showToast(databaseError.getMessage());
                finish();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.my_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.profile)
            moveIntent(UserProfileActivity.class, false);
        else if (item.getItemId() == R.id.logout) {
            logout();
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        setLoggedIn(false);
        sharedPreferences.edit().clear().apply();
        moveIntent(LoginActivity.class, true);
    }

    @Override
    public void onTabSelected(ActionBar.Tab tab, FragmentTransaction ft) {
        vpItems.setCurrentItem(tab.getPosition());
    }

    @Override
    public void onTabUnselected(ActionBar.Tab tab, FragmentTransaction ft) {

    }

    @Override
    public void onTabReselected(ActionBar.Tab tab, FragmentTransaction ft) {

    }

    @Override
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

    }

    @Override
    public void onPageSelected(int position) {
        actionBar.setSelectedNavigationItem(position);
    }

    @Override
    public void onPageScrollStateChanged(int state) {

    }

    @Override
    public void onClick(View view) {
        Intent intent = new Intent(this, AddItemActivity.class);
        if (view == fabAddFound)
            intent.putExtra("addItemType", "Found");
        else
            intent.putExtra("addItemType", "Lost");
        startActivity(intent);
    }

    private class ViewPagerAdapter extends PagerAdapter {
        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            int[] tabIds = {R.id.llLost, R.id.llFound};
            return findViewById(tabIds[position]);
        }

        @Override
        public int getCount() {
            return vpItems.getChildCount();
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
            return view == object;
        }
    }

    private class CustomAdapter extends BaseAdapter {
        ArrayList<Item> listItems;
        ListView listView;

        public CustomAdapter(ArrayList<Item> listItems, ListView listView) {
            this.listItems = listItems;
            this.listView = listView;
        }

        @Override
        public int getCount() {
            return listItems.size();
        }

        @Override
        public Object getItem(int i) {
            return listItems.get(i);
        }

        @Override
        public long getItemId(int i) {
            return i;
        }

        @NonNull
        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = getLayoutInflater().inflate(R.layout.row_items_list, null);
            TextView tvItemName = v.findViewById(R.id.tvName);
            TextView tvDescription = v.findViewById(R.id.tvDescription);
            TextView tvLocation = v.findViewById(R.id.tvLocation);
            TextView weekday = v.findViewById(R.id.weekday);
            TextView date = v.findViewById(R.id.date);
            TextView time = v.findViewById(R.id.time);
            LinearLayout llCall, llSms, llMail;
            llCall = v.findViewById(R.id.llCall);
            llSms = v.findViewById(R.id.llSms);
            llMail = v.findViewById(R.id.llMail);

            v.findViewById(R.id.card).setOnClickListener(view -> {
            });

            tvItemName.setText(listItems.get(position).getItemName());
            tvDescription.setText(listItems.get(position).getDescription());
            tvLocation.setText(listItems.get(position).getLocation());
            try {
                weekday.setText(new SimpleDateFormat("EEEE").format(new SimpleDateFormat("d.M.yyyy").parse(listItems.get(position).getDate())));
                date.setText(new SimpleDateFormat("MMM dd, yyyy").format(new SimpleDateFormat("d.M.yyyy").parse(listItems.get(position).getDate())));
            } catch (ParseException e) {
                e.printStackTrace();
            }
            time.setText(listItems.get(position).getTime());

            llCall.setOnClickListener(view1 -> checkPermissionAndCall(Manifest.permission.CALL_PHONE, false, () -> {
                String number = listItems.get(position).getPhone();
                Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + number));
                startActivity(callIntent);
            }));

            llSms.setOnClickListener(view1 -> {
                String number = listItems.get(position).getPhone();
                Intent callIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + number));
                startActivity(callIntent);
            });

            llMail.setOnClickListener(view1 -> {
                String mailId = listItems.get(position).getEmail();
                Intent callIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + mailId));
                startActivity(callIntent);
            });

            return v;
        }
    }

}
