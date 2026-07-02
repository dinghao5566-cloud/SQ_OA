package com.chat.uikit.chat.msgmodel;

import android.os.Parcel;
import android.os.Parcelable;

import com.xinbida.wukongim.message.type.WKMsgContentType;
import com.xinbida.wukongim.msgmodel.WKMediaMessageContent;
import com.xinbida.wukongim.msgmodel.WKMessageContent;

import org.json.JSONException;
import org.json.JSONObject;

public class WKFileContent extends WKMediaMessageContent {
    public String name;
    public String size;
    public String coverLocalPath;

    public static final Parcelable.Creator<WKFileContent> CREATOR = new Parcelable.Creator<WKFileContent>() {
        public WKFileContent createFromParcel(Parcel in) {
            return new WKFileContent(in);
        }

        public WKFileContent[] newArray(int size) {
            return new WKFileContent[size];
        }
    };

    public WKFileContent() {
        this.type = WKMsgContentType.WK_FILE;
    }

    public JSONObject encodeMsg() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("name", this.name);
            jsonObject.put("coverLocalPath", this.coverLocalPath);
            jsonObject.put("size", this.size);
            jsonObject.put("url", this.url);
            jsonObject.put("localPath", this.localPath);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return jsonObject;
    }

    public WKMessageContent decodeMsg(JSONObject jsonObject) {

        if (jsonObject.has("name")) {
            this.name = jsonObject.optString("name");
        }
        if (jsonObject.has("coverLocalPath")) {
            this.coverLocalPath = jsonObject.optString("coverLocalPath");
        }
        if (jsonObject.has("size")) {
            this.size = jsonObject.optString("size");
        }
        if (jsonObject.has("url")) {
            this.url = jsonObject.optString("url");
        }
        if (jsonObject.has("localPath")) {
            this.localPath = jsonObject.optString("localPath");
        }
        return this;
    }

    protected WKFileContent(Parcel in) {
        super(in);
        this.name = in.readString();
        this.coverLocalPath = in.readString();
        this.size = in.readString();
        this.url = in.readString();
        this.localPath = in.readString();
    }

    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(this.name);
        dest.writeString(this.coverLocalPath);
        dest.writeString(this.size);
        dest.writeString(this.url);
        dest.writeString(this.localPath);
    }

    public int describeContents() {
        return 0;
    }

    public String getDisplayContent() {
        return "[文件]";
    }

    public String getSearchableWord() {
        return "[文件]";
    }
}
