package hasmik.hakobyan.unihelp;

public class Profession {
    String name;
    String desc;
    public Profession() {}
    public Profession(String name, String description) {
        this.name = name;
        this.desc = description;
    }

    public String getName() {
        return name;
    }


    public void setName(String name) {
        this.name = name;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
