package net.engineeringdigest.journalApp.controller;

import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.repository.UserRepository;
import net.engineeringdigest.journalApp.service.JournalEntryService;
import net.engineeringdigest.journalApp.service.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/journal")
public class JournalEntryControllerv2 {
    @Autowired
    private JournalEntryService js;

    @Autowired
    private UserService us;

    @GetMapping
    public ResponseEntity<?> getAllJournalEntriesOfUser(){
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
        String userName=authentication.getName();
        User user=us.getByUsername(userName);
        List<JournalEntry> journalEntries=user.getJournalEntryList();
        if(!journalEntries.isEmpty() && journalEntries!=null){
            return new ResponseEntity<>(journalEntries,HttpStatus.OK);
        }
        return  new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PostMapping
    public ResponseEntity<JournalEntry> createJournalEntry(@RequestBody JournalEntry journalEntry){
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
        String userName=authentication.getName();
        JournalEntry createdJournal= js.createJournalEntry(journalEntry,userName);

        if(createdJournal!=null) {

            return new ResponseEntity<JournalEntry>(createdJournal, HttpStatus.CREATED);
        }
            else
            return new ResponseEntity<JournalEntry>(HttpStatus.BAD_REQUEST);
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<JournalEntry> findById(@PathVariable ObjectId id){
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
        String userName=authentication.getName();
        User user=us.getByUsername(userName);
        List<JournalEntry> journalEntries=user.getJournalEntryList();
        JournalEntry foundJournal=js.getById(id);
        if(foundJournal==null){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        boolean isOwner=false;
        for(JournalEntry je:journalEntries){
            if(je.getId().equals(foundJournal.getId()))
            {
                isOwner=true;
                break;
            }
        }

        if(!isOwner)
        {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
          return new ResponseEntity<JournalEntry>(foundJournal, HttpStatus.OK);

    }

    @PutMapping("/id/{id}")
    public ResponseEntity<?> UpdateById(@PathVariable ObjectId id,@RequestBody JournalEntry journalEntry){
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
        String userName=authentication.get();
        User user=us.getByUsername(userName);
        List<JournalEntry> journalEntries=user.getJournalEntryList();
        JournalEntry found= js.getById(id);
        if(found==null){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        List<JournalEntry> filterd= user.getJournalEntryList().stream().filter(x->x.getId().equals(found.getId())).collect(Collectors.toList());

        if(!filterd.isEmpty()) {
            JournalEntry updated = js.updateById(id, journalEntry);
            return new ResponseEntity<JournalEntry>(updated, HttpStatus.OK);
        }
        else{
            return  new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    @DeleteMapping("/id/{id}")
    public ResponseEntity<?> DeleteById(@PathVariable ObjectId id){
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
        String userName=authentication.getName();
        User user=us.getByUsername(userName);
        List<JournalEntry> journalEntries=user.getJournalEntryList();
        JournalEntry found= js.getById(id);
        if(found==null){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        List<JournalEntry> filterd= user.getJournalEntryList().stream().filter(x->x.getId().equals(found.getId())).collect(Collectors.toList());

        if(!filterd.isEmpty()) {
           boolean deleted= js.deleteById(id,userName);
            return new ResponseEntity<JournalEntry>(HttpStatus.NO_CONTENT);
        }
        else {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

}
