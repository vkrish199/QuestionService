package com.varun.QuestionService.daos;

import com.varun.QuestionService.models.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionDao extends JpaRepository<Question, Integer> {

    List<Question> findByCategory(String category);

    @Query(value = "select q.qid from questions q " +
            "where q.category= :category " +
            "order by random() limit :numQ",
            nativeQuery = true)
    List<Integer> findRandomQuestionsBYCategory(String category, int numQ);
}
