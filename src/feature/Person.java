package feature;

import java.time.LocalDate;

// 직접 입력한 사람과 저장된 친구를 같은 형태로 계산기에 전달한다. 검사에 필요한 정보만 채워도 된다.
public class Person {
    private String name;
    private String mbti;
    private LocalDate birthDate;

    public Person(String name) {
        this.name = name;
    }

    public Person(String name, LocalDate birthDate) {
        this(name);
        this.birthDate = birthDate;
    }

    // MBTI 직접 검사에서는 이름을 묻지 않으므로 유형만 채운 Person을 만든다.
    public static Person withMbti(String mbti) {
        Person person = new Person(null);
        person.setMbti(mbti);
        return person;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String getMbti() {
        return mbti;
    }

    public void setMbti(String mbti) {
        this.mbti = mbti;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }
}
