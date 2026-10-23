package com.ride.dao;


import jakarta.persistence.EntityManagerFactory;

import com.ride.util.DatabaseConnection;

public class BaseDao {
	EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
}
