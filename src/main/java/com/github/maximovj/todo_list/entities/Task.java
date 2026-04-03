package com.github.maximovj.todo_list.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "tbl_tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id", nullable = false, unique = true)
    private Long taskId;

    @Column(name = "task_name", nullable = false, unique = false)
    private String name;

    @Column(name = "task_description", nullable = false, unique = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "task_status")
    private StatusType status;

    public static enum StatusType {
        PENDING, IN_PROGRESS, COMPLETED
    }

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

}
