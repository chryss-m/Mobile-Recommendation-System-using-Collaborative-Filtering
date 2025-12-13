package com.chrysoula.front_thesis.ui;

import android.graphics.Rect;
import android.view.View;
import androidx.recyclerview.widget.RecyclerView;

//recycler view decorator that adds vertical spacing between items
public class SpacingDecoration extends RecyclerView.ItemDecoration {
    private final int space;   //pixels to apply between items
    public SpacingDecoration(int spaceDp) {
        this.space = spaceDp;
    }

    @Override public void getItemOffsets(Rect outRect, View v, RecyclerView parent, RecyclerView.State state) {
        outRect.top = space;

        //if the last item, add bottom spacing
        if (parent.getChildAdapterPosition(v) == state.getItemCount()-1) {
            outRect.bottom = space;
        }
    }
}
