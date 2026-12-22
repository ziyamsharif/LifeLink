package com.mycompany.emergencyblood.service;

import com.mycompany.emergencyblood.exception.InvalidRequestException;
import com.mycompany.emergencyblood.model.Location;
import com.mycompany.emergencyblood.util.Validation;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

// Resolves addresses using a basic free HTTP API (OpenStreetMap Nominatim)
// with a built-in fallback table for common Pakistani cities/areas.
// Rejects unknown or vague addresses strictly.
public class LocationService {
    private static final Map<String, double[]> KNOWN_LOCATIONS = new LinkedHashMap<>();

    static {
        // Specific areas first (longest/most specific match checked first).
        KNOWN_LOCATIONS.put("bahria university karachi", new double[]{24.8920, 67.0870});
        KNOWN_LOCATIONS.put("gulshan-e-iqbal", new double[]{24.9200, 67.0981});
        KNOWN_LOCATIONS.put("north nazimabad", new double[]{24.9372, 67.0422});
        KNOWN_LOCATIONS.put("federal b area", new double[]{24.9310, 67.0642});
        KNOWN_LOCATIONS.put("saddar hyderabad", new double[]{25.3969, 68.3688});
        KNOWN_LOCATIONS.put("saddar karachi", new double[]{24.8569, 67.0246});
        KNOWN_LOCATIONS.put("clifton karachi", new double[]{24.8138, 67.0299});
        KNOWN_LOCATIONS.put("dha karachi", new double[]{24.8065, 67.0587});
        KNOWN_LOCATIONS.put("bahadurabad", new double[]{24.8819, 67.0688});
        KNOWN_LOCATIONS.put("nazimabad", new double[]{24.9107, 67.0311});
        KNOWN_LOCATIONS.put("latifabad", new double[]{25.3679, 68.3526});
        KNOWN_LOCATIONS.put("qasimabad", new double[]{25.3944, 68.3340});
        KNOWN_LOCATIONS.put("jamshoro", new double[]{25.4361, 68.2802});
        KNOWN_LOCATIONS.put("korangi", new double[]{24.8350, 67.1200});
        KNOWN_LOCATIONS.put("malir", new double[]{24.8934, 67.2066});
        KNOWN_LOCATIONS.put("pechs", new double[]{24.8716, 67.0592});
        KNOWN_LOCATIONS.put("clifton", new double[]{24.8138, 67.0299});
        KNOWN_LOCATIONS.put("kotri", new double[]{25.3656, 68.3083});
        KNOWN_LOCATIONS.put("hyderabad", new double[]{25.3960, 68.3578});
        KNOWN_LOCATIONS.put("karachi", new double[]{24.8607, 67.0011});
        KNOWN_LOCATIONS.put("rawalpindi", new double[]{33.5651, 73.0169});
        KNOWN_LOCATIONS.put("faisalabad", new double[]{31.4504, 73.1350});
        KNOWN_LOCATIONS.put("islamabad", new double[]{33.6844, 73.0479});
        KNOWN_LOCATIONS.put("peshawar", new double[]{34.0151, 71.5249});
        KNOWN_LOCATIONS.put("lahore", new double[]{31.5204, 74.3587});
        KNOWN_LOCATIONS.put("multan", new double[]{30.1575, 71.5249});
        KNOWN_LOCATIONS.put("quetta", new double[]{30.1798, 66.9750});
        KNOWN_LOCATIONS.put("sukkur", new double[]{27.7052, 68.8574});
    }

    private boolean useRemoteApi = true;

    public LocationService() {
    }

    public LocationService(boolean useRemoteApi) {
        this.useRemoteApi = useRemoteApi;
    }

    public Location resolveLocation(String country, String city, String area, String streetAddress) throws InvalidRequestException {
        Validation.validateText(country, "Country");
        Validation.validateText(city, "City");
        Validation.validateText(area, "Area");
        Validation.validateAddress(streetAddress);

        String c = country.trim();
        String ci = city.trim();
        String a = area.trim();
        String st = streetAddress.trim();

        if (useRemoteApi) {
            String[] queries = {
                st + ", " + a + ", " + ci + ", " + c,
                a + ", " + ci + ", " + c,
                ci + ", " + c
            };
            for (String q : queries) {
                Location fromApi = fetchFromNominatim(q);
                if (fromApi != null) {
                    return new Location(c, ci, a, st, fromApi.getLatitude(), fromApi.getLongitude());
                }
            }
        }

        String[] fallbacks = {a + " " + ci, a, ci};
        for (String key : fallbacks) {
            Location fromTable = lookupKnownLocation(key);
            if (fromTable != null) {
                return new Location(c, ci, a, st, fromTable.getLatitude(), fromTable.getLongitude());
            }
        }

        throw new InvalidRequestException(
                "Could not verify location on map: \"" + Location.formatFullAddress(st, a, ci, c)
                + "\". Please check the country, city, and area names.");
    }

    public Location resolveAddress(String rawAddress) throws InvalidRequestException {
        Validation.validateAddress(rawAddress);
        String cleaned = rawAddress.trim();

        // 1. Try free geocoding API first (Nominatim).
        if (useRemoteApi) {
            Location fromApi = fetchFromNominatim(cleaned);
            if (fromApi != null) {
                return fromApi;
            }
        }

        // 2. Fallback to strict built-in Pakistan locations table.
        Location fromTable = lookupKnownLocation(cleaned);
        if (fromTable != null) {
            return fromTable;
        }

        // 3. Strict rejection when address cannot be verified.
        throw new InvalidRequestException(
                "Strict address check failed: \"" + cleaned + "\" could not be matched. "
                + "Enter a valid area/city (e.g., Clifton, Karachi or Latifabad, Hyderabad)."
        );
    }

    private Location fetchFromNominatim(String address) {
        HttpURLConnection conn = null;
        try {
            String query = URLEncoder.encode(address, StandardCharsets.UTF_8);
            String urlStr = "https://nominatim.openstreetmap.org/search?q=" + query + "&format=json&limit=1";
            conn = (HttpURLConnection) URI.create(urlStr).toURL().openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "EmergencyBloodDonorApp/1.0 (Student OOP Project)");
            conn.setConnectTimeout(3500);
            conn.setReadTimeout(3500);

            if (conn.getResponseCode() != 200) {
                return null;
            }

            StringBuilder json = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    json.append(line);
                }
            }

            String body = json.toString();
            String latStr = extractJsonString(body, "lat");
            String lonStr = extractJsonString(body, "lon");
            if (latStr == null || lonStr == null) {
                return null;
            }
            return new Location(address, Double.parseDouble(latStr), Double.parseDouble(lonStr));
        } catch (Exception e) {
            // Offline or API unreachable -> fall back to known table.
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String extractJsonString(String json, String key) {
        String marker = "\"" + key + "\":\"";
        int start = json.indexOf(marker);
        if (start < 0) {
            return null;
        }
        start += marker.length();
        int end = json.indexOf("\"", start);
        if (end < 0) {
            return null;
        }
        return json.substring(start, end);
    }

    private Location lookupKnownLocation(String address) {
        String normalized = address.toLowerCase().replace(",", " ").replaceAll("\\s+", " ").trim();
        for (Map.Entry<String, double[]> entry : KNOWN_LOCATIONS.entrySet()) {
            String key = entry.getKey();
            if (normalized.equals(key) || normalized.contains(key)) {
                double[] coords = entry.getValue();
                return new Location(address, coords[0], coords[1]);
            }
        }
        return null;
    }

    public boolean addressesMatchStrictly(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        String normA = a.toLowerCase().replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
        String normB = b.toLowerCase().replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
        return !normA.isEmpty() && normA.equals(normB);
    }
}
