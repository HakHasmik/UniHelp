package hasmik.hakobyan.unihelp;

public class TestQuestionItem {
    String question_text, text1, text2, text3, text4, text5,category;
    int option1, option2, option3, option4, option5, score;
    private int selectedOption = -1;
    public TestQuestionItem(String category,String question_text, int option1, int option2, int option3, int option4, int option5, String text1, String text2, String text3, String text4, String text5){
        this.category = category;
        this.question_text = question_text;
        this.text1 = text1;
        this.text2 = text2;
        this.option5 = option5;
        this.option3 = option3;
        this.option1 = option1;
        this.text5 = text5;
        this.text4 = text4;
        this.text3 = text3;
        this.option2 = option2;
        this.option4 = option4;
    }

    public String getCategory() {
        return category;
    }

    public int getScore() {
        switch (selectedOption) {
            case 0:
                score = -5;
                break;
            case 1:
                score = -2;
                break;
            case 2:
                score = 0;
                break;
            case 3:
                score = 2;
                break;
            case 4:
                score = 5;
                break;
            default:
                score = 0;
        }
        return score;
    }

    public int getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(int selectedOption) {
        this.selectedOption = selectedOption;
    }

    public String getQuestion_text() {
        return question_text;
    }

    public String getText1() {
        return text1;
    }

    public String getText2() {
        return text2;
    }

    public String getText3() {
        return text3;
    }

    public String getText4() {
        return text4;
    }

    public String getText5() {
        return text5;
    }

    public int getOption1() {
        return option1;
    }

    public int getOption2() {
        return option2;
    }

    public int getOption3() {
        return option3;
    }

    public int getOption4() {
        return option4;
    }

    public int getOption5() {
        return option5;
    }
}
