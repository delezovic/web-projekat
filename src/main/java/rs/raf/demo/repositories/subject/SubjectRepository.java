package rs.raf.demo.repositories.subject;

import rs.raf.demo.entities.Comment;
import rs.raf.demo.entities.Subject;

import java.util.List;

public interface SubjectRepository {
    public Subject addSubject(Subject subject);
    public List<Subject> allSubjects();
    public Subject findSubject(Integer id);
    public void deleteSubject(Integer id);
    public Comment addComment(Comment comment, Integer subjectId);
}
