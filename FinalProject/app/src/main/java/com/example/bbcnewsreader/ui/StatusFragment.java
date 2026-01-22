package com.example.bbcnewsreader.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.bbcnewsreader.R;

/**
 * Simple fragment used to satisfy the "Fragment somewhere in the UI" requirement.
 */
public class StatusFragment extends Fragment {

    public StatusFragment() {
        super(R.layout.fragment_status);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView tv = view.findViewById(R.id.tvStatus);
        tv.setText(getString(R.string.status_ready));
    }
}
