package net.broccoli.modules.levelsystem;

import net.broccoli.Broccoli;
import net.broccoli.modules.mysql.BroccoliData;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;

import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class LevelSystem {

    public static ArrayList<Member> user_crumbles = new ArrayList<>();

    private static BroccoliData broccoliData = new BroccoliData();

    public void init() {
        startTimer();
    }

    private void startTimer() {
        ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor();
        timer.scheduleAtFixedRate(new Runnable() {

            int crumbcount = LevelSystemConfig.CRUMBS_COUNT.getStandardcrumbs();

            public void run() {

                ArrayList<Member> voiceMembers = new ArrayList<Member>();

                for (VoiceChannel channel : Broccoli.getJda().getGuildById("1473415120179695923").getVoiceChannels()) {
                    if (channel.getMembers().size() > 1) {
                        for (Member member : channel.getMembers()) {
                            if (!member.getUser().isBot()) {
                                voiceMembers.add(member);
                            }
                        }
                    }
                }

                for (Member member : voiceMembers) {
                    updateCrumbles(member.getId(), getCrumbs(member.getId() + crumbcount));
                }


                for (Member member : LevelSystem.user_crumbles) {

                    if (member != null) {

                        if (!member.getUser().isBot()) {

                            if (!isCrumbledMember(member.getId())) {
                                insertMemberCrumble(member.getId());
                            }

                            updateCrumbles(member.getId(), getCrumbs(member.getId()) + crumbcount);

                        }
                    }
                }
                user_crumbles.clear();
            }
        }, 0, 1, TimeUnit.MINUTES);
    }


    public void createTables() {
        try {
            Statement statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS user_crumbles(userid VARCHAR(255), crumbles BIGINT);");

            statement.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            if (broccoliData.getConnection() != null) {
                broccoliData.close();
            }
        }
    }

    public Integer getCrumbs(String userid) {
        Statement statement = null;
        ResultSet set = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM user_crumbles WHERE userid = '" + userid + "';");

            if (set.next()) {
                return set.getInt("crumbles");
            } else {
                return null;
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

        return null;
    }

    public void updateCrumbles(String userid, Integer count) {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("UPDATE user_crumbles SET crumbles = " + count + " WHERE userid = '" + userid + "';");
            statement.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (broccoliData.getConnection() != null) {
                broccoliData.close();
            }
        }
    }

    public void insertMemberCrumble(String userid) {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("INSERT INTO user_crumbles(userid, crumbles) VALUES ('" + userid + "', 0);");
            statement.close();
        } catch (Exception exception) {
            exception.printStackTrace();
        } finally {
            if (broccoliData.getConnection() != null) {
                broccoliData.close();
            }
        }
    }

    public boolean isCrumbledMember(String userid) {
        Statement statement = null;
        ResultSet set = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT userid FROM user_crumbles WHERE userid = '" + userid + "';");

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

    public static ArrayList<Member> getCrumbledUsers() {
        return user_crumbles;
    }
}
