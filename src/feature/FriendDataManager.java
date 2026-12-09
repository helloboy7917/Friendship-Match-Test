package feature;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;

// 친구 목록과 다음 ID를 JSON 파일에서 읽고, 등록·수정·삭제가 끝날 때마다 같은 파일에 저장한다.
public class FriendDataManager {
    private final Path path;
    private final Gson gson;
    private final MbtiDataManager mbtiData = new MbtiDataManager();
    private Store store;

    // 파일 하나에 친구 목록과 다음에 발급할 ID를 함께 보관한다. 삭제된 친구의 ID도 다시 쓰지 않는다.
    private static class Store {
        int nextId = 1;
        ArrayList<Friend> friends = new ArrayList<>();
    }

    public FriendDataManager(Path path) throws IOException {
        this.path = path;
        // LocalDate를 JSON 문자열로 읽고 쓰도록 Gson에 알려준다.
        gson = new GsonBuilder().setPrettyPrinting().registerTypeAdapter(LocalDate.class, new TypeAdapter<LocalDate>() {
            public void write(JsonWriter out, LocalDate date) throws IOException { out.value(date.toString()); }
            public LocalDate read(JsonReader in) throws IOException { return LocalDate.parse(in.nextString()); }
        }.nullSafe()).create();
        load();
    }

    private void load() throws IOException {
        if (Files.notExists(path)) {
            save(new Store());
            return;
        }
        // 오류가 발생하면 빈 목록으로 덮어쓰지 않고 호출자에게 알린다.
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement json = JsonParser.parseReader(reader);
            if (!json.isJsonObject() || !json.getAsJsonObject().has("nextId") || !json.getAsJsonObject().has("friends"))
                throw new IOException("친구 파일 형식이 올바르지 않습니다.");
            Store loaded = gson.fromJson(json, Store.class);
            if (loaded == null || loaded.friends == null || loaded.nextId < 1) throw new IOException("친구 파일 형식이 올바르지 않습니다.");
            // 모든 친구의 ID가 발급 범위 안에 있고 이름이 있는지 검사한다.
            // seenIds.add가 false이면 앞에서 이미 읽은 ID다. 이때는 파일 전체를 잘못된 데이터로 처리한다.
            HashSet<Integer> seenIds = new HashSet<>();
            for (Friend f : loaded.friends) {
                if (f == null || f.getId() < 1 || f.getId() >= loaded.nextId || f.getName() == null || f.getName().trim().isEmpty())
                    throw new IOException("친구 파일에 잘못된 정보가 있습니다.");
                if (!seenIds.add(f.getId())) throw new IOException("친구 ID가 중복됩니다.");
            }
            store = loaded;
        } catch (JsonParseException | IllegalArgumentException e) {
            throw new IOException("친구 파일을 읽을 수 없습니다. 파일 내용을 확인해 주세요.", e);
        }
    }

    private void save(Store updated) throws IOException {
        Path absolute = path.toAbsolutePath();
        Files.createDirectories(absolute.getParent());
        Path temp = absolute.resolveSibling(absolute.getFileName() + ".tmp");
        // 먼저 임시 파일에 저장한 뒤 기존 파일을 교체한다.
        try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) { gson.toJson(updated, writer); }
        Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING);
        // 파일 교체까지 성공한 목록만 화면에 반영한다.
        store = updated;
    }

    // 목록을 복사해 반환하므로 화면에서 항목을 정렬하거나 지워도 저장 목록에는 영향을 주지 않는다.
    public ArrayList<Friend> getFriends() { return new ArrayList<>(store.friends); }

    // 같은 이름이 여럿일 수 있으므로 일치하는 친구를 모두 반환한다.
    public ArrayList<Friend> findByName(String name) {
        ArrayList<Friend> matches = new ArrayList<>();
        for (Friend friend : store.friends) if (friend.getName().equals(name)) matches.add(friend);
        return matches;
    }

    public Friend findById(int id) {
        int index = findIndex(id);
        return index < 0 ? null : store.friends.get(index);
    }

    public void add(String name, LocalDate date, String mbti) throws IOException {
        Friend friend = validatedFriend(store.nextId, name, date, mbti);
        // 변경은 복사본에 적용한다. 파일 쓰기가 실패해도 현재 목록과 다음 ID는 그대로 유지된다.
        Store updated = copy();
        updated.friends.add(friend);
        updated.nextId++;
        save(updated);
    }

    public void update(int id, String name, LocalDate date, String mbti) throws IOException {
        Friend friend = validatedFriend(id, name, date, mbti);
        int index = findIndex(id);
        if (index < 0) throw new IllegalArgumentException("친구를 찾을 수 없습니다.");
        Store updated = copy();
        // 친구를 새 객체로 교체하되 ID를 유지해 이름이 바뀌어도 같은 사람으로 식별한다.
        updated.friends.set(index, friend);
        save(updated);
    }

    public void delete(int id) throws IOException {
        int index = findIndex(id);
        if (index < 0) throw new IllegalArgumentException("친구를 찾을 수 없습니다.");
        Store updated = copy();
        updated.friends.remove(index);
        save(updated);
    }

    // ID는 고정되지만 목록에서의 위치는 삭제할 때 달라질 수 있다. 현재 위치를 찾아 반환하고, 없으면 -1을 반환한다.
    private int findIndex(int id) {
        for (int i = 0; i < store.friends.size(); i++) {
            if (store.friends.get(i).getId() == id) return i;
        }
        return -1;
    }

    private Store copy() {
        Store result = new Store(); result.nextId = store.nextId; result.friends = new ArrayList<>(store.friends); return result;
    }
    // 등록과 수정 모두 입력값을 한 번 정리한 뒤, 검사한 값 그대로 친구 객체를 만든다.
    private Friend validatedFriend(int id, String name, LocalDate date, String mbti) {
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.isEmpty()) throw new IllegalArgumentException("이름이 필요합니다.");
        if (date != null && (date.getYear() < 1 || date.getYear() > 9999)) throw new IllegalArgumentException("생년월일을 확인해 주세요.");
        String type = MbtiDataManager.normalizeType(mbti);
        if (!type.isEmpty() && !mbtiData.hasNormalizedType(type)) throw new IllegalArgumentException("올바른 MBTI가 아닙니다.");
        return new Friend(id, cleanName, date, type.isEmpty() ? null : type);
    }
}
