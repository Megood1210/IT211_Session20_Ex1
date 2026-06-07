package com.bai1.entity;
import com.bai1.enums.TokenType;
import jakarta.persistence.*;

import lombok.*;

@Entity
@Table(name = "tokens")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Token {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 1000)
    private String tokenValue;

    @Enumerated(EnumType.STRING)
    private TokenType tokenType;

    private boolean revoked;

    private boolean expired;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "employee_id")
    private Employee employee;
}