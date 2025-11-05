package fr.utcapitole.demo.entities;

import javax.persistence.*; 

@Entity
@DiscriminatorValue("Answer")
public class Answer extends Message {
    private boolean resolving = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = true)
    private Question question;
    public Question getQuestion() { 
        return question;
         }
    public void setQuestion(Question question) { 
        this.question = question;
        }
    public boolean isResolving() {
        return resolving;
          }
  public void setResolving(boolean resolving) {
               this.resolving = resolving;
          }

}