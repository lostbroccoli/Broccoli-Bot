package net.broccoli.modules.automatedmessages;

import net.broccoli.modules.mysql.BroccoliData;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class AutoMessages {

    private Integer id;
    private String text;
    private Integer delay;
    private String unit;

    public AutoMessages(String text, Integer delay, String unit) {
        this.text = text;
        this.delay = delay;
        this.unit = unit;
    }

    public AutoMessages() {
    }

    public Integer getId() {
        Statement statement = null;
        ResultSet set = null;
        Integer index = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM automessages;");
            while (set.next()) {
                if (set.getString("text") != null) {
                    if (set.getString("text").equals(text)) {
                        index = set.getInt("id");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                set.close();
                statement.close();
                broccoliData.getConnection().close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return index;
    }

    public String getText() {
        return text;
    }

    public Integer getDelay() {
        return delay;
    }

    public String getUnit() {
        return unit;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setDelay(Integer delay) {
        this.delay = delay;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }


    private BroccoliData broccoliData = new BroccoliData();

    public void createTables() {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS automessages(id BIGINT AUTO_INCREMENT PRIMARY KEY, text VARCHAR(255), delay BIGINT, unit VARCHAR(3));");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                statement.close();
                broccoliData.getConnection().close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public void insert(AutoMessages autoMessage) {
        PreparedStatement statement = null;
        try {
            statement = broccoliData.getConnection().prepareStatement("INSERT INTO automessages (text, delay, unit) VALUES (?, ?, ?);");
            statement.setString(1, autoMessage.getText());
            statement.setInt(2, autoMessage.getDelay());
            statement.setString(3, autoMessage.getUnit());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                statement.close();
                broccoliData.getConnection().close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public ArrayList<AutoMessages> getAllMessages() {
        Statement statement = null;
        ArrayList<AutoMessages> messages = new ArrayList<>();
        ResultSet set = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM automessages;");
            while (set.next()) {
                messages.add(new AutoMessages(set.getString("text"), set.getInt("delay"), set.getString("unit")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                set.close();
                statement.close();
                broccoliData.getConnection().close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return messages;
    }



    public void deleteMessages(Integer id) {
        PreparedStatement statement = null;
        try {
            statement = broccoliData.getConnection().prepareStatement("DELETE FROM automessages WHERE id = ?;");
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                statement.close();
                broccoliData.getConnection().close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }
}
