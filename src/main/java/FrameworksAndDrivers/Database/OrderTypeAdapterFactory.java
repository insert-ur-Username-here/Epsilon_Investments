package FrameworksAndDrivers.Database;

import Entities.LimitOrder;
import Entities.MarketOrder;
import Entities.Order;
import com.google.gson.Gson;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;

final class OrderTypeAdapterFactory implements TypeAdapterFactory {

    @Override
    @SuppressWarnings("unchecked")
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
        if (!Order.class.isAssignableFrom(type.getRawType())) {
            return null;
        }

        TypeAdapter<MarketOrder> marketAdapter = gson.getDelegateAdapter(this, TypeToken.get(MarketOrder.class));
        TypeAdapter<LimitOrder> limitAdapter = gson.getDelegateAdapter(this, TypeToken.get(LimitOrder.class));
        TypeAdapter<Order> adapter = new TypeAdapter<Order>() {
            @Override
            public void write(JsonWriter writer, Order order) throws IOException {
                JsonObject json;
                if (order instanceof MarketOrder) {
                    json = marketAdapter.toJsonTree((MarketOrder) order).getAsJsonObject();
                    json.addProperty("orderType", "market");
                } else if (order instanceof LimitOrder) {
                    json = limitAdapter.toJsonTree((LimitOrder) order).getAsJsonObject();
                    json.addProperty("orderType", "limit");
                } else {
                    throw new JsonIOException("Unsupported order class: " + order.getClass().getName());
                }
                gson.toJson(json, writer);
            }

            @Override
            public Order read(JsonReader reader) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                String orderType = json.has("orderType") ? json.get("orderType").getAsString() : legacyOrderType(json);
                switch (orderType) {
                    case "market":
                        return marketAdapter.fromJsonTree(json);
                    case "limit":
                        return limitAdapter.fromJsonTree(json);
                    default:
                        throw new JsonIOException("Unsupported saved order type: " + orderType);
                }
            }
        };
        return (TypeAdapter<T>) adapter.nullSafe();
    }

    private static String legacyOrderType(JsonObject order) {
        // Old files stored a price for either order type without recording which type it was.
        // Completed orders never execute again. Use the stored price as a limit for pending orders.
        return order.get("filledQuantity").getAsInt() == order.get("quantity").getAsInt() ? "market" : "limit";
    }
}
