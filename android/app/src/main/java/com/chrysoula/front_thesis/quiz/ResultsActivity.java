package com.chrysoula.front_thesis.quiz;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.chrysoula.front_thesis.R;
import com.chrysoula.front_thesis.LocationHelper;
import com.chrysoula.front_thesis.log_reg_model.UserSession;
import com.chrysoula.front_thesis.model.AnswerMapper;
import com.chrysoula.front_thesis.model.DTOback;
import com.chrysoula.front_thesis.model.RecommendationItem;
import com.chrysoula.front_thesis.model.RecommendationResponse;
import com.chrysoula.front_thesis.model.UserRecoPlaceLogRequest;
import com.chrysoula.front_thesis.net.ApiClient;
import com.chrysoula.front_thesis.ui.RecommendationAdapter;
import com.chrysoula.front_thesis.ui.SpacingDecoration;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ResultsActivity extends AppCompatActivity {

    private TextView Status;   //current status
    private RecommendationAdapter adapter;

    private List<String> lastRequestTags = new ArrayList<>();   //requested tags by last response --> needed if the user goes

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_results);
        Status = findViewById(R.id.tvStatus);

        RecyclerView rv = findViewById(R.id.list);
        adapter = new RecommendationAdapter();

        //we log the visit if the user press the button
        adapter.setOnItemActionListener(item -> {
            sendVisitedLog(item);
        });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
        rv.addItemDecoration(new SpacingDecoration(dp(12)));

        //read user's answers from the quiz
        ArrayList<Integer> answers = getIntent().getIntegerArrayListExtra("selections");
        List<Integer> selections = (answers != null) ? answers : new ArrayList<>();

        Status.setText("Loading…");

        //get location → map answers → POST to backend
        LocationHelper.getLastKnown(this, (lat, lon) -> {
            DTOback payload = AnswerMapper.map(selections, lat, lon);

            ApiClient.get().fetch(payload).enqueue(new Callback<RecommendationResponse>() {
                @Override
                public void onResponse(Call<RecommendationResponse> call, Response<RecommendationResponse> resp) {

                    if (!resp.isSuccessful() || resp.body() == null) {
                        Status.setText("Server error: " + resp.code());
                        adapter.submitList(new ArrayList<>());
                        return;
                    }

                    RecommendationResponse body = resp.body();

                    //load requested tags
                    if (body.requestTags != null) {
                        lastRequestTags = body.requestTags;
                    }
                    else {
                        lastRequestTags = new ArrayList<>();
                    }

                    //extract items
                    List<RecommendationItem> items = body.items;
                    int count = (items == null) ? 0 : items.size();
                    Status.setText("Found " + count + " items");
                    render(items);
                }

                @Override
                public void onFailure(Call<RecommendationResponse> call, Throwable t) {
                    Status.setText("Network error: " + t.getMessage());
                    adapter.submitList(new ArrayList<>());
                }
            });
        });
    }

    //update the recycler view with the new items
    private void render(List<RecommendationItem> items) {
        adapter.submitList(items == null ? new ArrayList<>() : new ArrayList<>(items));
    }


    private int dp(int dps) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dps * density);
    }

    private void sendVisitedLog(RecommendationItem item) {
        if (item == null || item.id == null) {
            Toast.makeText(this, "Missing place id", Toast.LENGTH_SHORT).show();
            return;
        }

        //get who is logged in
        java.util.UUID userId = UserSession.getUserId();
        if (userId == null) {
            Toast.makeText(this,
                    "You must be logged in to record a visit.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        //requests tags
        List<String> tags = (lastRequestTags != null) ? lastRequestTags : new ArrayList<>();


        UserRecoPlaceLogRequest body = new UserRecoPlaceLogRequest(userId, item.id, tags);

        //call backend to log the visit
        ApiClient.get().logPlaceVisit(body).enqueue(new Callback<Void>() {

            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {

                if (response.isSuccessful()) {
                    Toast.makeText(ResultsActivity.this, "Recorded visit to " + item.name, Toast.LENGTH_SHORT).show();

                }
                else if (response.code() == 404) {
                    Toast.makeText(ResultsActivity.this, "User or Place not found.", Toast.LENGTH_SHORT).show();

                }
                else if (response.code() == 400) {
                    Toast.makeText(ResultsActivity.this, "Wrong request.", Toast.LENGTH_SHORT).show();

                }
                else {
                    Toast.makeText(ResultsActivity.this, "Failed to record visit: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {

                Toast.makeText(ResultsActivity.this, "Error recording visit: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}
