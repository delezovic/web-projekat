package rs.raf.demo.repositories.reaction;

import rs.raf.demo.entities.Reaction;
import rs.raf.demo.entities.reaction.ReactionType;
import rs.raf.demo.entities.reaction.TargetType;

import java.util.List;

public interface ReactionRepository {
    Reaction addOrUpdate(Reaction reaction) throws Exception;
    List<Reaction> findByTarget(Integer targetId, TargetType targetType, int page);
    int countReactions(Integer targetId, TargetType targetType, ReactionType type);
}
