package hasmik.hakobyan.unihelp;

public class TestSpecificQuestionItem extends TestQuestionItem{
    private int selectedOption = -1;
    public TestSpecificQuestionItem(String category, String question_text, int option1, int option2, int option3, int option4, int option5, String text1, String text2, String text3, String text4, String text5) {
        super(category, question_text, option1, option2, option3, option4, option5, text1, text2, text3, text4, text5);
    }

    public String getCategory() {
        return category;
    }

    public int getScore() {
        switch (selectedOption) {
            case 0:
                score = -3;
                break;
            case 1:
                score = -1;
                break;
            case 2:
                score = 0;
                break;
            case 3:
                score = 3;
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
