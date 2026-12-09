package feature;

import java.util.List;
import java.util.Map;

// JSON 필드와 같은 이름으로 선언해 Gson이 유형별 정보와 두 유형의 조합별 설명을 각각 읽어 들인다.
public class MbtiCompatibilityData {
    public Meta meta;
    public Map<String, MbtiType> types;
    public Map<String, Combination> combinations;

    // 데이터 전체의 제목, 유형 수, 조합 키 형식처럼 파일 자체를 설명하는 정보다.
    public static class Meta {
        public String title;
        public String description;
        public int typeCount;
        public int combinationCount;
        public String keyFormat;
        public String notice;
    }

    // 한 유형의 성격 설명·강점·주의점을 담는다. 두 유형 사이의 궁합 설명은 아래 Combination에 담긴다.
    public static class MbtiType {
        public String description;
        public String strength;
        public String caution;
    }

    public static class Combination {
        public String typeA;
        public String typeB;
        public List<String> goodPoints;
        public List<String> cautionPoints;
    }
}
