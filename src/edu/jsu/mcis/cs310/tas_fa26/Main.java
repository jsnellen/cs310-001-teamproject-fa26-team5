package edu.jsu.mcis.cs310.tas_fa26;

/*
Ahmad Ogletree, Vehbi Bera Papuccu, Omer Avci ,Resh Vallukattil,Arun Kumar Yadav
*/

import edu.jsu.mcis.cs310.tas_fa26.dao.BadgeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import java.time.*;
import java.util.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;

public class Main {

    public static void main(String[] args) {
        
        // Test Database Connectivity.  First, get DAO objects ...

        DAOFactory daoFactory = new DAOFactory("tas.jdbc");
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        
        // ... then, attempt to find a badge ...

        Badge b = badgeDAO.find("C4F37EFF");
        
        // Output should be: "Test Badge: #C4F37EFF (Welch, Travis C)"
        
        System.err.println("Test Badge: " + b.toString());

    }

}
