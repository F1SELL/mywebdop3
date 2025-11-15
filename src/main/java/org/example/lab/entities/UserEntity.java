package org.example.lab.entities;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "users")
public class UserEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<PointEntity> resultsHistory;

    @Id
    private String id;

    @Column(name="useragent", nullable = false)
    private String userAgent;

    public UserEntity(){
        resultsHistory = new ArrayList<>();
    }

    public List<PointEntity> getResultsHistory() {
        return resultsHistory;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void addPoint(PointEntity pointEntity){
        pointEntity.setUser(this);
        resultsHistory.add(pointEntity);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        UserEntity that = (UserEntity) o;
        return id != null && id.equals(that.id);
    }

   @Override
   public int hashCode(){
        return id.hashCode();
   }

   @Override
   public String toString(){
        return this.id + " | "+this.userAgent;
   }
}
