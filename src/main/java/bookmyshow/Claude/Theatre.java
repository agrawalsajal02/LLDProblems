package bookmyshow.Claude;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Theatre {
    private final String theatreId;
    private final String name;
    private final City city;
    private final List<Screen> screens = new ArrayList<>();

    public Theatre(String theatreId, String name, City city) {
        this.theatreId = theatreId;
        this.name = name;
        this.city = city;
    }

    public String getTheatreId() {
        return theatreId;
    }

    public String getName() {
        return name;
    }

    public City getCity() {
        return city;
    }

    public List<Screen> getScreens() {
        return Collections.unmodifiableList(screens);
    }

    public void addScreen(Screen screen) {
        screens.add(screen);
    }

    public Screen getScreen(String screenId) {
        return screens.stream()
            .filter(screen -> screen.getScreenId().equals(screenId))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Screen not found: " + screenId));
    }
}
