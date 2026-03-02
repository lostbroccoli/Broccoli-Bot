package net.broccoli.modules.levelsystem;

import net.broccoli.modules.levelsystem.utils.CrumbData;
import net.dv8tion.jda.api.entities.Member;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

public class LevelSystem {

    public static ArrayList<Member> user_crumbles = new ArrayList<>();

    private static CrumbData  crumbData = new CrumbData();

    private void startTimer() {
        Timer timer = new Timer();

        timer.schedule( new TimerTask() {
            public void run() {
                 for(Member member : LevelSystem.user_crumbles) {
                     if(member.getUser().isBot()) {
                        return;
                     }
                     if(crumbData.getCrumbs(member.getId()) == null) {
                         crumbData.insertMemberCrumble(member.getId());
                         return;
                     }

                     crumbData.updateCrumbles(member.getId(), crumbData.getCrumbs(member.getId()) + LevelSystemConfig.CRUMBS_COUNT.getStandardcrumbs());
                 }
                 user_crumbles.clear();
            }
        }, 0, 60*1000);
    }

    public void init() {

        startTimer();
    }
}
