package rs.raf.demo.repositories.tag;

import rs.raf.demo.entities.Tag;
import java.util.List;

public interface TagRepository {
    Tag addTag(Tag tag);
    List<Tag> allTags(int page);
    Tag findTag(Integer id);
    Tag findByName(String name);
    void deleteTag(Integer id);
    Tag updateTag(Tag tag);
}
