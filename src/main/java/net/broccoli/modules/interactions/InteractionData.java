package net.broccoli.modules.interactions;

import net.broccoli.modules.mysql.BroccoliData;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class InteractionData {

    private BroccoliData broccoliData = new BroccoliData();

    public void createTables() {
        try {
            Statement statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS interactions(id BIGINT PRIMARY KEY AUTO_INCREMENT, gifurl VARCHAR(255), category VARCHAR(255));");

            statement.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            if (broccoliData.getConnection() != null) {
                broccoliData.close();
            }
        }
    }

    public List<String> getGifs(String category) {
        Statement statement = null;
        ResultSet set = null;
        List<String> gifs = new ArrayList<>();

        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT gifurl FROM interactions WHERE category = '" + category + "';");

            while (set.next()) {
                gifs.add(set.getString("gifurl"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (statement != null) {
                    statement.close();
                }
                if (set != null) {
                    set.close();
                }
                if (broccoliData.getConnection() != null) {
                    broccoliData.close();
                }

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        return gifs;
    }

    public void insertGif(String url, String category) {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("INSERT IGNORE INTO interactions(gifurl, category) VALUES ('" +  url + "', '" + category + "');");
            statement.close();
        } catch (Exception exception) {
            exception.printStackTrace();
        } finally {
            if (broccoliData.getConnection() != null) {
                broccoliData.close();
            }
        }
    }

    public boolean gifExists(String url) {
        Statement statement = null;
        ResultSet set = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT gifurl FROM interactions WHERE gifurl = '" + url + "';");

            if (set.next()) {
                return true;
            } else {
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (statement != null) {
                    statement.close();
                }
                if (set != null) {
                    set.close();
                }
                if (broccoliData.getConnection() != null) {
                    broccoliData.close();
                }

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        return false;
    }
}
