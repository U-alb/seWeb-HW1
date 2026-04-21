package src.org.seweb.recipe.service;

import src.org.seweb.recipe.model.User;
import src.org.seweb.recipe.model.Users;
import src.org.seweb.recipe.utils.XmlUtils;
import jakarta.xml.bind.JAXBException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private XmlUtils xmlUtils;

    public List<User> getAllUsers() throws JAXBException {
        Users users = xmlUtils.readUsers();
        return users.getUsers() != null ? users.getUsers() : new ArrayList<>();
    }

    public User getFirstUser() throws JAXBException {
        List<User> users = getAllUsers();
        return users.isEmpty() ? null : users.get(0);
    }

    public void saveUser(User user) throws JAXBException {
        Users users = xmlUtils.readUsers();
        if (users.getUsers() == null) {
            users.setUsers(new ArrayList<>());
        }
        int maxId = users.getUsers().stream().mapToInt(User::getId).max().orElse(0);
        user.setId(maxId + 1);
        users.getUsers().add(user);
        xmlUtils.writeUsers(users);
    }
}