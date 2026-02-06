package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;



public record NotificationRequest(String app_id,
                                  String[] include_player_ids,

                                  Content headings,

                                  Content contents) {
}
