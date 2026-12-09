package feature;

import java.time.LocalDate;

/** 파일에 저장되는 친구 정보. ID는 이름이 같아도 서로를 구별한다. */
public class Friend {
    private int id;
    private String name;
    // 생년월일과 MBTI는 선택 항목이다. 등록할 때 생략하면 null로 보관하고 화면에 미등록으로 표시한다.
    private LocalDate birthDate;
    private String mbti;

    public Friend(int id, String name, LocalDate birthDate, String mbti) {
        this.id = id;
        this.name = name;
        this.birthDate = birthDate;
        this.mbti = mbti;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getMbti() { return mbti; }

    // 저장에 쓰는 ID는 친구 선택에만 필요하다. 이름·생년월일·MBTI를 계산용 객체에 옮긴다.
    public Person toPerson() {
        Person person = new Person(name, birthDate);
        person.setMbti(mbti);
        return person;
    }
}
