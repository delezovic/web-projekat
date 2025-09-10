package rs.raf.demo.services;

import rs.raf.demo.entities.Reaction;
import rs.raf.demo.entities.reaction.ReactionType;
import rs.raf.demo.entities.reaction.TargetType;
import rs.raf.demo.repositories.reaction.ReactionRepository;

import javax.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;

public class ReactionService {

    @Inject
    private ReactionRepository reactionRepository;

    public Reaction react(String email, Integer targetId, TargetType targetType, ReactionType type) throws Exception {
        Reaction reaction = new Reaction(email, targetId, type, targetType, LocalDateTime.now());
        return reactionRepository.addOrUpdate(reaction);
    }
    public List<Reaction> getReactions(Integer targetId, TargetType targetType, int page) { return reactionRepository.findByTarget(targetId, targetType, page); }
    public int countLikes(Integer targetId, TargetType targetType) { return reactionRepository.countReactions(targetId, targetType, ReactionType.LIKE); }
    public int countDislikes(Integer targetId, TargetType targetType) { return reactionRepository.countReactions(targetId, targetType, ReactionType.DISLIKE); }
}
