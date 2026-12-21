package com.eventmanagement.service;
import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.stereotype.Service; import java.util.*;
@Service public class CrudService {
 public <T> T save(JpaRepository<T,String> r,T x){return r.save(x);}
 public <T> T get(JpaRepository<T,String> r,String id){return r.findById(id).orElseThrow(()->new NoSuchElementException("Resource not found"));}
 public <T> void delete(JpaRepository<T,String> r,String id){if(!r.existsById(id))throw new NoSuchElementException("Resource not found");r.deleteById(id);}
}
