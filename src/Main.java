import ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        // 메뉴를 닫으면 start()가 끝나고 main도 함께 종료된다.
        new ConsoleUI().start();
    }
}
