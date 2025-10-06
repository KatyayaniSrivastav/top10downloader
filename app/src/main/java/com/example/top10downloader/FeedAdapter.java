package com.example.top10downloader;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class FeedAdapter <T extends FeedEntry>  extends ArrayAdapter  {
    private static final String TAG = "FeedAdapter";
    private final int layoutResource;
    private final LayoutInflater layoutInflater;
    private final List<T> applications;

    public FeedAdapter(@NonNull Context context, int resource, @NonNull List<T> applications) {
        super(context, resource, applications);
        this.layoutResource = resource;
        this.layoutInflater = LayoutInflater.from(context);
        this.applications = applications;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        VeiwHolder veiwHolder;

        if (convertView == null) {
            convertView = layoutInflater.inflate(layoutResource, parent, false);

            veiwHolder = new VeiwHolder(convertView);
            convertView.setTag(veiwHolder);
        } else {
            veiwHolder = (VeiwHolder) convertView.getTag();
        }

        //   TextView tvName = convertView.findViewById(R.id.tvName);
        //   TextView tvArtist = convertView.findViewById(R.id.tvArtist);
        //TextView tvSummary = convertView.findViewById(R.id.tvSummary);

        T currentApp = applications.get(position);

        veiwHolder.tvName.setText(currentApp.getName());
        veiwHolder.tvArtist.setText(currentApp.getArtist());
        veiwHolder.tvSummary.setText(currentApp.getSummary());


        return convertView;
    }

    @Override
    public int getCount() {
        return applications.size();
    }

    private class VeiwHolder {
        final TextView tvName;
        final TextView tvArtist;
        final TextView tvSummary;

        VeiwHolder(View v) {
            this.tvName = v.findViewById(R.id.tvName);
            this.tvArtist = v.findViewById(R.id.tvArtist);
            this.tvSummary = v.findViewById(R.id.tvSummary);
        }
    }
}
