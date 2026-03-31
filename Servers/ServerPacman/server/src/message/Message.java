package message;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Classe de base pour tous les messages échangés entre le client et le serveur.
 */
public class Message {

	/** 
	 * Types de messages possibles.
	*/
	public enum Type {
		REQUEST,
		SUBMIT,
		RETURN,
		ACTION,
		STOP,
		GAME_NEW,
		GAME_UPDATE,
		GAME_END,
		GAME_COUNTDOWN
	}

	public Type type;

	/**
	 * Parse un message JSON en un objet Message spécifique selon son type.
	 * 
	 * @param gson
	 * @param json
	 * @return
	 */
	public static Message parse(Gson gson, String json) {
		JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
		if (!obj.has("type")) return null;

		Type type = gson.fromJson(obj.get("type"), Type.class);
		if (type == null) return null;

		switch (type) {
			case REQUEST:
				return gson.fromJson(json, RequestMsg.class);
			case SUBMIT:
				return gson.fromJson(json, SubmitMsg.class);
			case RETURN:
				return gson.fromJson(json, ReturnMsg.class);
			case ACTION:
				return gson.fromJson(json, ActionMsg.class);
			case STOP:
				return gson.fromJson(json, StopMsg.class);
			case GAME_NEW:
				return gson.fromJson(json, GameNewMsg.class);
			case GAME_UPDATE:
				return gson.fromJson(json, GameUpdateMsg.class);
			case GAME_END:
				return gson.fromJson(json, GameEndMsg.class);
			case GAME_COUNTDOWN:
				return gson.fromJson(json, GameCountdownMsg.class);
			default:
				return null;
		}
	}
}
