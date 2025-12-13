package com.chrysoula.front_thesis.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.chrysoula.front_thesis.R;
import com.chrysoula.front_thesis.model.RecommendationItem;
import com.google.android.material.button.MaterialButton;
import java.util.Locale;


//adapter for displaying a list of recommendation items
public class RecommendationAdapter extends ListAdapter<RecommendationItem, RecommendationAdapter.VH> {

    public interface OnItemActionListener {
        void onVisited(RecommendationItem item);
    }

    private OnItemActionListener actionListener;

    public void setOnItemActionListener(OnItemActionListener listener) {
        this.actionListener = listener;
    }

    public RecommendationAdapter() {
        super(DIFF);
    }

    //used by ListAdapter to decide which items changed
    static final DiffUtil.ItemCallback<RecommendationItem> DIFF = new DiffUtil.ItemCallback<RecommendationItem>() {

        //two items are same if they have the same no null id
        @Override
        public boolean areItemsTheSame(@NonNull RecommendationItem a, @NonNull RecommendationItem b) {
            return a.id != null && a.id.equals(b.id);
        }

        @Override
        public boolean areContentsTheSame(@NonNull RecommendationItem a, @NonNull RecommendationItem b) {
            return eq(a.name, b.name) && a.score == b.score && a.distance_m == b.distance_m;
        }
        private boolean eq(Object x, Object y) { return x == y || (x != null && x.equals(y)); }
    };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recommendation, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {

        RecommendationItem it = getItem(pos);
        Context ctx = h.itemView.getContext();

        h.name.setText(it.name);  //main name-title

        String type = it.type != null ? it.type.name() : "?";
        String rating = (it.meta != null && it.meta.rating != null) ? String.format(Locale.US, "  •  ★ %.1f", it.meta.rating) : "";

        h.meta.setText(type + rating);

        h.addr.setText(it.address != null ? it.address : "");
        h.distance.setText(formatDistance(it.distance_m));
        h.score.setText(String.format(Locale.US, "score %.2f", it.score));

        h.itemView.setOnClickListener(v -> openPlace(ctx, it));

        // Directions button
        if (h.btnDirections != null) {
            h.btnDirections.setOnClickListener(v -> openDirections(ctx, it));
        }

        // ΝΕΟ: κουμπί "Πήγα"
        if (h.btnVisited != null) {
            h.btnVisited.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onVisited(it);
                }
                else {
                }
            });
        }

        h.itemView.setOnLongClickListener(v -> {copyAddress(ctx, it);
            return true;
        });
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, meta, addr, distance, score;
        ImageButton btnDirections;
        MaterialButton btnVisited;

        VH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvName);
            meta = itemView.findViewById(R.id.tvMeta);
            addr = itemView.findViewById(R.id.tvAddress);
            distance = itemView.findViewById(R.id.tvDistance);
            score = itemView.findViewById(R.id.tvScore);
            btnDirections = itemView.findViewById(R.id.btnDirections);
            btnVisited = itemView.findViewById(R.id.btnVisited);
        }
    }

    private static String formatDistance(long meters) {
        if (meters < 1000) return meters + " m";
        return String.format(Locale.US, "%.1f km", meters / 1000.0);
    }

    private static void openPlace(Context ctx, RecommendationItem it) {

        String label = it.name != null ? it.name : "";
        String uri = String.format(Locale.US,
                "geo:%f,%f?q=%f,%f(%s)", it.lat, it.lon, it.lat, it.lon, Uri.encode(label));

        launchMaps(ctx, uri);
    }

    private static void openDirections(Context ctx, RecommendationItem it) {
        String nav = String.format(Locale.US, "google.navigation:q=%f,%f", it.lat, it.lon);

        Intent appIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(nav));
        appIntent.setPackage("com.google.android.apps.maps");

        try {
            ctx.startActivity(appIntent);
        } catch (Exception e) {
            String web = String.format(Locale.US,
                    "https://www.google.com/maps/dir/?api=1&destination=%f,%f", it.lat, it.lon);
            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(web));
            ctx.startActivity(webIntent);
        }
    }

    private static void copyAddress(Context ctx, RecommendationItem it) {
        String addr = it.address != null ? it.address : "";
        String text = String.format(Locale.US, "%s\n(%.6f, %.6f)", addr, it.lat, it.lon);
        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("location", text));
        Toast.makeText(ctx, "Copied address", Toast.LENGTH_SHORT).show();
    }

    private static void launchMaps(Context ctx, String uri) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        intent.setPackage("com.google.android.apps.maps");
        try {
            ctx.startActivity(intent);
        } catch (Exception e) {
            intent.setPackage(null);
            ctx.startActivity(intent);
        }
    }
}
