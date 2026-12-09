package feature;

import java.util.ArrayList;
import java.util.List;

public class CompatibilityRankingService {
    // 순위표 한 줄에 들어갈 두 친구와 점수를 묶는다. rank는 모든 조합을 정렬한 뒤에 정한다.
    public static class Ranking {
        public final Friend first;
        public final Friend second;
        public final int score;
        public int rank;
        Ranking(Friend first, Friend second, int score) { this.first = first; this.second = second; this.score = score; }
    }

    public ArrayList<Ranking> calculate(List<Friend> friends, boolean birth) {
        ArrayList<Ranking> result = new ArrayList<>();
        CompatibilityTest test = birth ? new BirthCompatibilityTest() : new NameCompatibilityTest();
        // 중첩 for문에서 j를 i+1부터 시작해 각 조합을 한 번만 계산한다.
        for (int i = 0; i < friends.size(); i++) {
            for (int j = i + 1; j < friends.size(); j++) {
                Friend a = friends.get(i), b = friends.get(j);
                // 생년월일 점수에는 두 날짜가 모두 필요하므로 날짜가 빠진 조합만 건너뛴다.
                if (birth && (a.getBirthDate() == null || b.getBirthDate() == null)) continue;
                // 한 쌍 안에서도 이름과 ID 순서를 맞춰, 친구 등록 순서가 바뀌어도 같은 쪽에 표시한다.
                if (compareFriend(a, b) > 0) { Friend temp = a; a = b; b = temp; }
                int score = test.calculate(a.toPerson(), b.toPerson()).getScore();
                result.add(new Ranking(a, b, score));
            }
        }
        // 점수가 높은 조합부터 정렬하고, 동점이면 두 친구의 이름과 ID 순서로 표시한다.
        result.sort(this::compare);
        // 바로 앞과 동점이면 앞의 순위를 이어받는다. 예를 들어 90점, 90점, 80점은 1위, 1위, 3위다.
        for (int i = 0; i < result.size(); i++) {
            result.get(i).rank = i > 0 && result.get(i).score == result.get(i - 1).score ? result.get(i - 1).rank : i + 1;
        }
        return result;
    }
    private int compare(Ranking a, Ranking b) {
        if (a.score != b.score) return Integer.compare(b.score, a.score);
        int first = a.first.getName().compareTo(b.first.getName());
        if (first != 0) return first;
        int second = a.second.getName().compareTo(b.second.getName());
        if (second != 0) return second;
        int firstId = Integer.compare(a.first.getId(), b.first.getId());
        return firstId != 0 ? firstId : Integer.compare(a.second.getId(), b.second.getId());
    }
    private int compareFriend(Friend a, Friend b) {
        int name = a.getName().compareTo(b.getName());
        return name != 0 ? name : Integer.compare(a.getId(), b.getId());
    }
}
