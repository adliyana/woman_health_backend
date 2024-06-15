package health.lifestyle.my.health_lifestyle.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import health.lifestyle.my.health_lifestyle.model.Group;
import health.lifestyle.my.health_lifestyle.repository.GroupRepository;

@Service
public class GroupService {

    @Autowired
    private GroupRepository groupRepos;

    public Group createGroup(String name) {
        Group group = new Group();
        group.setName(name);
        return groupRepos.save(group);
    }
}
