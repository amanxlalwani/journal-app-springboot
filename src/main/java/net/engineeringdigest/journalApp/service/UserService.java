package net.engineeringdigest.journalApp.service;

import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.repository.UserRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private static final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();

    public User createUser(User user){

        user.setPassword(encoder.encode(user.getPassword()));
        List<String> roles=new ArrayList<>();
        roles.add("USER");
        user.setRoles(roles);
        User newUser=userRepository.insert(user);
        userRepository.save(newUser);
        return newUser;
    }


    public User createAdmin(User user){

        user.setPassword(encoder.encode(user.getPassword()));
        List<String> roles=Arrays.asList("USER","ADMIN");
        user.setRoles(roles);
        User newUser=userRepository.insert(user);
        userRepository.save(newUser);
        return newUser;
    }

    public User saveUser(User user){
        userRepository.save(user);
        return user;
    }
    public List<User> getAll(){
        List<User> users=userRepository.findAll();
        return users;
    }

    public boolean addJournal(String userName,JournalEntry journalEntry){
        try {
            User u = userRepository.findByuserName(userName);
            u.getJournalEntryList().add(journalEntry);
            userRepository.save(u);
            return true;
        }
        catch (Exception e){
            return  false;
        }
        }

    public User getById(ObjectId id){
        try {
            User u = userRepository.findById(id).get();
            return u;
        }
        catch (NoSuchElementException e){
            return null;
        }
    }
    public User getByUsername(String username){
        try {
            User u = userRepository.findByuserName(username);
            return u;
        }
        catch (NoSuchElementException e){
            return null;
        }
    }

    public boolean deleteByUserName(String username){
        try {
            userRepository.deleteByuserName(username);
            return true;
        }
        catch (NoSuchElementException e){
            return false;
        }
    }


    public User updateByUserName(User user,String userName){
        try {
            User u = userRepository.findByuserName(userName);
            u.setUserName(user.getUserName());
            u.setPassword(encoder.encode(user.getPassword()));
            userRepository.save(u);
            return u;
        }
        catch (NoSuchElementException e){
            return null;
        }

    }

    public boolean deleteById(ObjectId id){
        try {
            User u = userRepository.findById(id).get();
            userRepository.deleteById(id);
            return true;
        }
        catch (NoSuchElementException e){
            return false;
        }

    }
}
