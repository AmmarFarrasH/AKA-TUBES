public class Restaurant {
    private final String name;
    private final String city;
    private final String cuisines;
    private final double rating;
    
    public Restaurant(String name, String city, String cuisines, double rating) {
        this.name = name;
        this.city = city;
        this.cuisines = cuisines;
        this.rating = rating;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getCuisines() {
        return cuisines;
    }

    public double getRating() {
        return rating;
    }
}