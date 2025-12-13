package com.chrysoula.front_thesis.net;

import android.os.Build;
import androidx.annotation.RequiresApi;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.time.OffsetDateTime;

//used in order to serialize and deserialize OffsetDateTime objects
public final class OffsetDateTimeAdapter extends TypeAdapter<OffsetDateTime> {

    @Override public void write(JsonWriter out, OffsetDateTime v) throws IOException {

        if (v == null) {
            out.nullValue();
            return;
        }
        //write the value using the ISO-8601 format
        out.value(v.toString());
    }

    //reads an ISO-8601 string and returns an OffsetDateTime object
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override public OffsetDateTime read(JsonReader in) throws IOException {

        JsonToken t = in.peek();
        if (t == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        String s = in.nextString();
        if (s == null || s.isBlank()) {
            return null;
        }

        return OffsetDateTime.parse(s);
    }
}
