package net.broccoli.modules.levelsystem;

import net.broccoli.modules.mysql.BroccoliData;
import org.w3c.dom.css.CSSStyleDeclaration;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class LevelSystemManager {

    public static ArrayList<CrumbledUser> user_crumbles = new ArrayList<>();

    private static BroccoliData broccoliData = new BroccoliData();


    public void startTimer() {
        ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor();

        timer.scheduleAtFixedRate(new Runnable() {

            public void run() {

                if(user_crumbles.isEmpty()) return;

                for(CrumbledUser crumbledUser : user_crumbles) {
                    updateCrumbles(crumbledUser, crumbledUser.getCrumbles() + 5);
                }

                user_crumbles.clear();
            }
        }, 0, 1, TimeUnit.MINUTES);
    }


    public void createTables() {
        try {
            Statement statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS levelsystem_user_crumbles(id BIGINT AUTO_INCREMENT PRIMARY KEY, serverid VARCHAR(255), userid VARCHAR(255), crumbles BIGINT, purchased_colorroles VARCHAR(255));");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS levelsystem_purchasable_roles(id BIGINT AUTO_INCREMENT PRIMARY KEY, serverid VARCHAR(255), roleid VARCHAR(255), prize BIGINT);");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS levelsystem(id BIGINT AUTO_INCREMENT PRIMARY KEY, serverid VARCHAR(255), channel VARCHAR(255), title VARCHAR(255), descr VARCHAR(255), colorcode VARCHAR(255), teamroles VARCHAR(255));");
            statement.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public LevelSystem getLevelSystem(String serverid) {
        Statement statement = null;
        ResultSet set = null;
        LevelSystem levelSystem = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM levelsystem WHERE serverid = '" + serverid + "';");

            while (set.next()) {
                levelSystem = new LevelSystem(serverid, set.getString("channel"), set.getString("title"), set.getString("descr"), set.getString("colorcode"), List.of(set.getString("teamroles").split(",")));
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

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        return levelSystem;
    }

    public CrumbledUser getCrumbledUser(String serverid, String userid) {
        Statement statement = null;
        ResultSet set = null;
        CrumbledUser crumbledUser = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM levelsystem_user_crumbles WHERE userid = '" + userid + "' AND serverid = '" + serverid + "';");

            while (set.next()) {
                crumbledUser = new CrumbledUser(serverid, userid, set.getLong("crumbles"), set.getString("purchased_colorroles"));
            }

            if(crumbledUser == null) {
                crumbledUser = insertMemberCrumble(serverid, userid);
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

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        return crumbledUser;
    }

    public ArrayList<PurchasableRole> getPurchasableRoles(String serverid) {
        Statement statement = null;
        ResultSet set = null;
        ArrayList<PurchasableRole> purchasableRoles = new ArrayList<>();
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM levelsystem_purchasable_roles WHERE serverid = '" + serverid + "';");

            while (set.next()) {
                purchasableRoles.add(new PurchasableRole(serverid, set.getString("roleid"), set.getLong("prize")));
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

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        return purchasableRoles;
    }

    public ArrayList<String> getOwnedRoles(CrumbledUser user) {
        Statement statement = null;
        ResultSet set = null;
        ArrayList<String> ownedroles = new ArrayList<>();
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM levelsystem_user_crumbles WHERE serverid = '" + user.getServerid() + "' AND userid = '" + user.getUserid() + "';");

            while (set.next()) {
                if(set.getString("purchased_colorroles") == null) {
                    ownedroles.add(null);
                }else{
                    ownedroles.addAll(List.of(set.getString("purchased_colorroles").split(",")));
                }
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

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        return ownedroles;
    }

    public PurchasableRole getPurchasableRole(String serverid, String roleid) {
        Statement statement = null;
        ResultSet set = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM levelsystem_purchasable_roles WHERE serverid = '" + serverid + "' AND roleid = '" + roleid + "';");

            while (set.next()) {
                return new PurchasableRole(serverid, set.getString("roleid"), set.getLong("prize"));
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

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        return null;
    }





    public Integer getCrumbs(CrumbledUser user) {
        Statement statement = null;
        ResultSet set = null;

        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT crumbles FROM levelsystem_user_crumbles WHERE userid = '" + user.getUserid() + "' AND serverid = '" + user.getServerid() + "';");

            if (set.next()) {
                return set.getInt("crumbles");
            } else {
                return 0;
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

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        return 0;
    }

    public void updateCrumbles(CrumbledUser user, Long count) {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("UPDATE levelsystem_user_crumbles SET crumbles = " + count + " WHERE userid = '" + user.getUserid() + "' AND serverid = '" + user.getServerid() + "';");
            statement.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                statement.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public CrumbledUser insertMemberCrumble(String serverid, String userid) {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("INSERT INTO levelsystem_user_crumbles(serverid, userid, crumbles, purchased_colorroles) VALUES ('" + serverid + "', '" + userid + "', 0, 'null');");
            statement.close();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return new CrumbledUser(serverid, userid, 0L, null);
    }

    public static ArrayList<CrumbledUser> getCrumbledUsers() {
        return user_crumbles;
    }

    public void updatePurchasedItems(CrumbledUser user, String roleid) {
        PreparedStatement statement = null;
        try {
            statement = broccoliData.getConnection().prepareStatement("UPDATE levelsystem_user_crumbles SET purchased_colorroles = ? WHERE userid = ? AND serverid = ?;");
            ArrayList<String> list = getOwnedRoles(user);
            list.add(roleid);
            statement.setString(1, String.valueOf(list));
            statement.setString(2, user.getUserid());
            statement.setString(3, user.getServerid());
            statement.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                statement.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
