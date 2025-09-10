package rs.raf.demo.services;

import rs.raf.demo.entities.Tag;
import rs.raf.demo.repositories.tag.TagRepository;

import javax.inject.Inject;
import java.util.List;

public class TagService {

    @Inject
    private TagRepository tagRepository;

    public Tag addTag(Tag tag) { return tagRepository.addTag(tag); }
    public Tag findTag(Integer id) { return tagRepository.findTag(id); }
    public Tag findByName(String name) { return tagRepository.findByName(name); }
    public List<Tag> allTags(int page) { return tagRepository.allTags(page); }
    public void deleteTag(Integer id) { tagRepository.deleteTag(id); }
    public Tag updateTag(Tag tag) { return tagRepository.updateTag(tag); }

}
