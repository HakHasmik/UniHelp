package hasmik.hakobyan.unihelp;

import com.google.firebase.firestore.DocumentId;

import java.util.List;

public class University {
    @DocumentId
    private String id;
    private String name;
    private String country;
    private List<String> category;
    private String image_url;
    private String description;
    private boolean is_liked;
    private int match;

    public int getMatch() {
        return match;
    }

    public void setMatch(int match) {
        this.match = match;
    }

    public University() {
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public University(String name, String country, List<String> category, String image_url, String description, boolean is_liked) {
        this.name = name;
        this.country = country;
        this.image_url = image_url;
        this.description = description;
        this.is_liked = is_liked;
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setCategory(List<String> category) {
        this.category = category;
    }

    public List<String> getCategory() {
        return category;
    }

    public boolean isIs_liked() {
        return is_liked;
    }

    public String getImage_url() {
        return image_url;
    }

    public void setImage_url(String image_url) {
        this.image_url = image_url;
    }

    public void setIs_liked(boolean is_liked) {
        this.is_liked = is_liked;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}