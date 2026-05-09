package hasmik.hakobyan.unihelp;

class CategoryData {
    public int imageResId, color,background;
    public String title;
    public String description,main_description;


    public CategoryData(int background,int imageResId, int color, String title, String description,String main_description) {
        this.background = background;
        this.color = color;
        this.imageResId = imageResId;
        this.title = title;
        this.description = description;
        this.main_description = main_description;
    }
}