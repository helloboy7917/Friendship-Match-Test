package feature;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** MBTI 유형의 유효성을 검사하고 조합별 설명을 조회한다. */
public class MbtiDataManager {
    private MbtiCompatibilityData data;

    private synchronized MbtiCompatibilityData data() {
        // 첫 조회 때만 파일을 열고, 구조 확인이 끝난 데이터를 필드에 보관해 다음 조회에서 재사용한다.
        if (data == null) {
            try (InputStream stream = MbtiDataManager.class.getResourceAsStream("/mbti_compatibility.json")) {
                if (stream == null) throw new IOException("MBTI JSON 리소스를 찾을 수 없습니다.");
                try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                    MbtiCompatibilityData loaded = new Gson().fromJson(reader, MbtiCompatibilityData.class);
                    if (loaded == null || loaded.meta == null || loaded.types == null || loaded.combinations == null) {
                        throw new IOException("MBTI JSON의 구조가 올바르지 않습니다.");
                    }
                    data = loaded;
                }
            } catch (JsonParseException e) {
                throw new IllegalStateException("MBTI JSON을 해석할 수 없습니다.", e);
            } catch (IOException e) {
                throw new UncheckedIOException("MBTI 데이터를 읽을 수 없습니다.", e);
            }
        }
        return data;
    }

    public static String normalizeType(String type) {
        // 양쪽 공백을 제거하고 대문자로 통일해 입력값과 JSON에 기록된 유형 이름을 같은 기준으로 비교한다.
        return type == null ? "" : type.trim().toUpperCase(Locale.ROOT);
    }

    public boolean isValidType(String type) {
        return hasNormalizedType(normalizeType(type));
    }

    // 등록·수정 과정에서 이미 대문자로 정리한 유형은 다시 변환하지 않고 유형 표에서 바로 찾는다.
    boolean hasNormalizedType(String type) {
        return data().types.containsKey(type);
    }

    public MbtiCompatibilityData.Combination getCombination(String key) {
        MbtiCompatibilityData.Combination combination = data().combinations.get(key);
        if (combination == null) throw new IllegalArgumentException("해당 MBTI 조합을 찾을 수 없습니다: " + key);
        return combination;
    }

}
