import ui.ConsoleUI;

// 프로그램의 시작점. 여기서 콘솔 화면을 열면 이후의 메뉴 선택은 ConsoleUI가 처리한다.
public class Main {
    public static void main(String[] args) {
        // 메뉴를 닫으면 start()가 끝나고 main도 함께 종료된다.
        new ConsoleUI().start();
    }
}
