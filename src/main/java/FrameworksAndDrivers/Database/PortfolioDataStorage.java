package FrameworksAndDrivers.Database;

import ApplicationBusinessRules.PortfolioDataAccessInterface;
import Entities.Portfolio;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;

public class PortfolioDataStorage implements PortfolioDataAccessInterface {

    private final Path file;
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapterFactory(new OrderTypeAdapterFactory())
            .registerTypeAdapter(LocalDate.class, asText(LocalDate::parse))
            .registerTypeAdapter(LocalDateTime.class, asText(LocalDateTime::parse))
            .setPrettyPrinting()
            .create();

    public PortfolioDataStorage(Path file) {
        this.file = Objects.requireNonNull(file);
    }

    // Stores java.time values as ISO text, e.g. "2026-12-04"
    private static <T> Object asText(Function<String, T> parser) {
        return new TypeAdapter<T>() {
            @Override
            public void write(com.google.gson.stream.JsonWriter out, T value) throws IOException {
                out.value(value.toString());
            }

            @Override
            public T read(com.google.gson.stream.JsonReader in) throws IOException {
                return parser.apply(in.nextString());
            }
        }.nullSafe();
    }

    @Override
    public synchronized Optional<Portfolio> findById(UUID portfolioId) {
        return Optional.ofNullable(load().get(portfolioId));
    }

    @Override
    public synchronized List<Portfolio> findAll() {
        return new ArrayList<>(load().values());
    }

    public synchronized boolean existsByName(String name) {
        return load().values().stream()
                .anyMatch(p -> p.getPortfolioName().equalsIgnoreCase(name));
    }

    @Override
    // Adds a new portfolio, or replaces the one with the same ID
    public synchronized void save(Portfolio portfolio) {
        Map<UUID, Portfolio> portfolios = load();
        portfolios.put(portfolio.getPortfolioId(), portfolio);
        write(portfolios.values());
    }

    @Override
    public synchronized void delete(UUID portfolioId) {
        Map<UUID, Portfolio> portfolios = load();
        if (portfolios.remove(portfolioId) == null) {
            System.out.println("Failed to remove");
        }
        write(portfolios.values());
    }

    // File handling
    private Map<UUID, Portfolio> load() {
        Map<UUID, Portfolio> portfolios = new LinkedHashMap<>();
        if (Files.notExists(file)) {
            return portfolios;
        }
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            List<Portfolio> stored = gson.fromJson(
                    json, new TypeToken<List<Portfolio>>() {
                    }.getType());
            if (stored != null) {
                for (Portfolio p : stored) {
                    portfolios.put(p.getPortfolioId(), p);
                }
            }
            return portfolios;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file, e);
        }
    }

    // Writes to a temporary file first, so a crash cannot leave half a file
    private void write(Collection<Portfolio> portfolios) {
        try {
            Path target = file.toAbsolutePath();
            Files.createDirectories(target.getParent());
            Path temp = target.resolveSibling(target.getFileName() + ".tmp");
            Files.writeString(temp, gson.toJson(portfolios), StandardCharsets.UTF_8);
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        }
    }
}
