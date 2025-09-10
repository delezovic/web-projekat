package rs.raf.demo.services;

import rs.raf.demo.entities.Comment;
import rs.raf.demo.repositories.comment.CommentRepository;

import javax.inject.Inject;
import java.util.List;

public class CommentService {

    @Inject
    private CommentRepository commentRepository;

    public Comment addComment(Comment comment) { return commentRepository.addComment(comment); }
    public List<Comment> findCommentsByEvent(Integer eventId, int page) { return commentRepository.findCommentsByEvent(eventId, page); }
    public void deleteComment(Integer id) { commentRepository.deleteComment(id); }
    public Comment updateComment(Comment comment) { return commentRepository.updateComment(comment); }
    public Comment findComment(Integer id) { return commentRepository.findComment(id); }
}
