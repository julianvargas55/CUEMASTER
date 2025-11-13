package sena.adso.util;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.time.LocalDate;

public class LocalDateAdapter extends TypeAdapter<LocalDate> {
    @Override
    public void write(JsonWriter out, LocalDate value) throws IOException {
        if (value == null) { out.nullValue(); return; }
        out.value(value.toString());
    }

    @Override
    public LocalDate read(JsonReader in) throws IOException {
        String s = in.nextString();
        return (s == null || s.isEmpty()) ? null : LocalDate.parse(s);
    }
}
