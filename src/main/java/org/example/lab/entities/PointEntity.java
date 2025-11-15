package org.example.lab.entities;


import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name="results")
public class PointEntity implements Serializable {

    private static final long serialVersionUID = 1L;


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name="x", nullable = false)
    private BigDecimal x;

    @Column(name="y", nullable = false)
    private BigDecimal y;

    @Column(name="r", nullable = false)
    private Float r;

    @Column(name="hit", nullable = false)
    private Boolean hit;

    @Column(name="request_time", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date currentTime;

    @Column(name="execution_time", nullable = false)
    private Long executionTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public BigDecimal getX() {
        return x;
    }

    public void setX(BigDecimal x) {
        this.x = x;
    }

    public BigDecimal getY() {
        return y;
    }

    public void setY(BigDecimal y) {
        this.y = y;
    }

    public Float getR() {
        return r;
    }

    public void setR(Float r) {
        this.r = r;
    }

    public Boolean getHit() {
        return hit;
    }

    public void setHit(Boolean hit) {
        this.hit = hit;
    }

    public Date getCurrentTime() {
        return currentTime;
    }

    public void setCurrentTime(Date currentTime) {
        this.currentTime = currentTime;
    }

    public Long getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(Long executionTime) {
        this.executionTime = executionTime;
    }

    public UserEntity getUser(){
        return this.user;
    }

    public void setUser(UserEntity user){
        this.user = user;
    }

    public PointEntity(){

    }

    @Override
    public boolean equals(Object o){
        if (this==o ) return true;
        if (o==null|| getClass() != o.getClass()) return false;
        PointEntity point = (PointEntity) o;

        return id != null && id.equals(point.getId());
    }

    @Override
    public int hashCode(){
        return id.hashCode();
    }


}
