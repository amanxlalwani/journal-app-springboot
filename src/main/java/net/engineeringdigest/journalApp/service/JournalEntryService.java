package net.engineeringdigest.journalApp.service;

import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.repository.JournalEntryRepository;
import net.engineeringdigest.journalApp.repository.UserRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class JournalEntryService {
   @Autowired
   private JournalEntryRepository repository;
   @Autowired
   private UserService us;

   @Transactional
   public JournalEntry createJournalEntry(JournalEntry journalEntry, String userName ){

       journalEntry.setDate(LocalDateTime.now());
       JournalEntry newJournal=repository.insert(journalEntry);
       repository.save(newJournal);
       User user=us.getByUsername(userName);
//       user.setUserName(null);
       us.addJournal(userName,newJournal);
       return newJournal;
   }
   public List<JournalEntry> getAll(){
       List<JournalEntry> journalEntries=repository.findAll();
       return journalEntries;
   }

   public JournalEntry getById(ObjectId id){
       try {
           JournalEntry je = repository.findById(id).get();
            return je;
        }
       catch (NoSuchElementException e){
           return null;
       }
       }

   public JournalEntry updateById(ObjectId id,JournalEntry journalEntry){
       try {
           JournalEntry je = repository.findById(id).get();
           je.setTitle(journalEntry.getTitle()!=null && !journalEntry.getTitle().equals("")? journalEntry.getTitle() : je.getTitle() );
           je.setContent(journalEntry.getContent()!=null && !journalEntry.getContent().equals("")? journalEntry.getContent() : je.getContent());
           je.setDate(LocalDateTime.now());
           repository.save(je);
           return je;
       }
       catch (NoSuchElementException e){
           return null;
       }

   }

    public boolean deleteById(ObjectId id,String userName){
        try {
            User u=us.getByUsername(userName);
            JournalEntry je = repository.findById(id).get();
            u.getJournalEntryList().removeIf(x->x.getId().equals(id));
            us.saveUser(u);
            repository.deleteById(id);
            return true;
        }
        catch (NoSuchElementException e){
            return false;
        }

    }
}
