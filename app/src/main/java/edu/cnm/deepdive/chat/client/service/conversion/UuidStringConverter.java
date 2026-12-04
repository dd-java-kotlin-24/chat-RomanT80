package edu.cnm.deepdive.chat.client.service.conversion;

import com.squareup.moshi.FromJson;
import com.squareup.moshi.ToJson;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

@Singleton
public class UuidStringConverter {

  @Inject
  UuidStringConverter() {
  }

  @ToJson
  public @Nullable String uuidToString(@Nullable UUID value) {
    return (value != null) ? value.toString() : null;
  }

  @FromJson
  public UUID stringToUuid(String value) {
    return (value != null) ? UUID.fromString(value) : null;
  }



}
