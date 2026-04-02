package com.churchdevinearch.service.support;

import com.churchdevinearch.entity.Branch;
import com.churchdevinearch.entity.Church;
import com.churchdevinearch.entity.Diocese;
import com.churchdevinearch.entity.Event;
import com.churchdevinearch.entity.Member;
import com.churchdevinearch.entity.User;
import com.churchdevinearch.exception.BadRequestException;
import com.churchdevinearch.exception.ForbiddenOperationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class HierarchyScopeService {

    private final CurrentRequestService currentRequestService;

    public HierarchyScopeService(CurrentRequestService currentRequestService) {
        this.currentRequestService = currentRequestService;
    }

    public record ResolvedHierarchy(Church church, Branch branch) {
    }

    public List<Diocese> filterDioceses(List<Diocese> dioceses) {
        return dioceses.stream()
                .filter(this::canAccessDiocese)
                .toList();
    }

    public List<Church> filterChurches(List<Church> churches) {
        return churches.stream()
                .filter(this::canAccessChurch)
                .toList();
    }

    public List<Branch> filterBranches(List<Branch> branches) {
        return branches.stream()
                .filter(this::canAccessBranch)
                .toList();
    }

    public List<Member> filterMembers(List<Member> members) {
        return members.stream()
                .filter(this::canAccessMember)
                .toList();
    }

    public List<Event> filterEvents(List<Event> events) {
        return events.stream()
                .filter(this::canAccessEvent)
                .toList();
    }

    public void ensureAccessibleDiocese(Diocese diocese) {
        if (!canAccessDiocese(diocese)) {
            throw new ForbiddenOperationException("Diocese is outside the current user's scope.");
        }
    }

    public void ensureAccessibleChurch(Church church) {
        if (!canAccessChurch(church)) {
            throw new ForbiddenOperationException("Church is outside the current user's scope.");
        }
    }

    public void ensureAccessibleBranch(Branch branch) {
        if (!canAccessBranch(branch)) {
            throw new ForbiddenOperationException("Branch is outside the current user's scope.");
        }
    }

    public void ensureAccessibleMember(Member member) {
        if (!canAccessMember(member)) {
            throw new ForbiddenOperationException("Member is outside the current user's scope.");
        }
    }

    public void ensureAccessibleEvent(Event event) {
        if (!canAccessEvent(event)) {
            throw new ForbiddenOperationException("Event is outside the current user's scope.");
        }
    }

    public ResolvedHierarchy resolveHierarchy(Church requestedChurch, Branch requestedBranch) {
        User user = currentRequestService.currentUser();
        Branch branch = requestedBranch != null ? requestedBranch : user.getBranch();
        Church church = requestedChurch != null ? requestedChurch : user.getChurch();

        if (branch != null && church == null) {
            church = branch.getChurch();
        }

        ensureHierarchyConsistency(church, branch);
        if (church != null) {
            ensureAccessibleChurch(church);
        }
        if (branch != null) {
            ensureAccessibleBranch(branch);
        }

        return new ResolvedHierarchy(church, branch);
    }

    public void ensureMemberMatchesHierarchy(Member member, Church church, Branch branch, String label) {
        ensureAccessibleMember(member);

        if (branch != null) {
            if (member.getBranch() == null || !Objects.equals(member.getBranch().getId(), branch.getId())) {
                throw new BadRequestException(label + " must belong to the selected branch.");
            }
            return;
        }

        if (church != null) {
            Long memberChurchId = member.getChurch() != null
                    ? member.getChurch().getId()
                    : member.getBranch() != null ? member.getBranch().getChurch().getId() : null;
            if (!Objects.equals(memberChurchId, church.getId())) {
                throw new BadRequestException(label + " must belong to the selected church.");
            }
        }
    }

    public boolean canAccessDiocese(Diocese diocese) {
        User user = currentRequestService.currentUser();
        Long scopeDioceseId = effectiveDioceseId(user);
        return scopeDioceseId == null || (diocese != null && Objects.equals(diocese.getId(), scopeDioceseId));
    }

    public boolean canAccessChurch(Church church) {
        User user = currentRequestService.currentUser();
        if (church == null) {
            return user.getChurch() == null && user.getBranch() == null;
        }

        Long scopeDioceseId = effectiveDioceseId(user);
        if (scopeDioceseId != null && !Objects.equals(church.getDiocese().getId(), scopeDioceseId)) {
            return false;
        }

        Long scopeChurchId = effectiveChurchId(user);
        return scopeChurchId == null || Objects.equals(church.getId(), scopeChurchId);
    }

    public boolean canAccessBranch(Branch branch) {
        User user = currentRequestService.currentUser();
        if (branch == null) {
            return user.getBranch() == null;
        }

        if (!canAccessChurch(branch.getChurch())) {
            return false;
        }

        Long scopeBranchId = effectiveBranchId(user);
        return scopeBranchId == null || Objects.equals(branch.getId(), scopeBranchId);
    }

    public boolean canAccessMember(Member member) {
        if (member == null) {
            return false;
        }

        if (member.getBranch() != null) {
            return canAccessBranch(member.getBranch());
        }
        if (member.getChurch() != null) {
            return canAccessChurch(member.getChurch());
        }

        User user = currentRequestService.currentUser();
        return effectiveDioceseId(user) == null && effectiveChurchId(user) == null && effectiveBranchId(user) == null;
    }

    public boolean canAccessEvent(Event event) {
        if (event == null) {
            return false;
        }

        if (event.getBranch() != null) {
            return canAccessBranch(event.getBranch());
        }
        if (event.getChurch() != null) {
            return canAccessChurch(event.getChurch());
        }

        User user = currentRequestService.currentUser();
        return effectiveDioceseId(user) == null && effectiveChurchId(user) == null && effectiveBranchId(user) == null;
    }

    private void ensureHierarchyConsistency(Church church, Branch branch) {
        if (branch != null && church != null && !Objects.equals(branch.getChurch().getId(), church.getId())) {
            throw new BadRequestException("Branch does not belong to the selected church.");
        }
    }

    private Long effectiveDioceseId(User user) {
        if (user.getDiocese() != null) {
            return user.getDiocese().getId();
        }
        if (user.getChurch() != null) {
            return user.getChurch().getDiocese().getId();
        }
        if (user.getBranch() != null) {
            return user.getBranch().getChurch().getDiocese().getId();
        }
        return null;
    }

    private Long effectiveChurchId(User user) {
        if (user.getBranch() != null) {
            return user.getBranch().getChurch().getId();
        }
        return user.getChurch() != null ? user.getChurch().getId() : null;
    }

    private Long effectiveBranchId(User user) {
        return user.getBranch() != null ? user.getBranch().getId() : null;
    }
}
