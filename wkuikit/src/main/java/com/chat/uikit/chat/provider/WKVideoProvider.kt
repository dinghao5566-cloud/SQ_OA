package com.chat.uikit.chat.provider

import android.app.Activity
import android.content.Intent
import android.text.TextUtils
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.content.DialogInterface
import android.widget.TextView
import androidx.appcompat.widget.AppCompatTextView
import com.alibaba.fastjson.JSONObject
import com.bumptech.glide.Glide
import com.chat.base.act.PlayVideoActivity
import com.chat.base.config.WKApiConfig
import com.chat.base.endpoint.EndpointManager
import com.chat.base.endpoint.EndpointSID
import com.chat.base.endpoint.entity.ChatChooseContacts
import com.chat.base.endpoint.entity.ChooseChatMenu
import com.chat.base.msg.ChatAdapter
import com.chat.base.msgitem.WKChatBaseProvider
import com.chat.base.msgitem.WKChatIteMsgFromType
import com.chat.base.msgitem.WKContentType
import com.chat.base.msgitem.WKMsgBgType
import com.chat.base.msgitem.WKUIChatMsgItemEntity
import com.chat.base.ui.Theme
import com.chat.base.ui.components.FilterImageView
import com.chat.base.ui.components.SecretDeleteTimer
import com.chat.base.utils.AndroidUtilities
import com.chat.base.utils.LayoutHelper
import com.chat.base.utils.WKDialogUtils
import com.chat.base.utils.WKDialogUtils.IImagePopupListener
import com.chat.base.utils.WKFileUtils
import com.chat.base.utils.WKTimeUtils
import com.chat.base.utils.WKToastUtils
import com.chat.base.views.CircularProgressView
import com.chat.base.ui.components.AlertDialog
import com.chat.base.views.CustomImageViewerPopup.IImgPopupMenu
import com.chat.base.views.blurview.ShapeBlurView
import com.chat.uikit.R
import com.chat.uikit.utils.DhUtils
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.xinbida.wukongim.WKIM
import com.xinbida.wukongim.entity.WKCMD
import com.xinbida.wukongim.entity.WKCMDKeys
import com.xinbida.wukongim.entity.WKChannel
import com.xinbida.wukongim.entity.WKMsg
import com.xinbida.wukongim.message.type.WKMsgContentType
import com.xinbida.wukongim.msgmodel.WKImageContent
import com.chat.base.entity.PopupMenuItem
import com.chat.base.net.ud.WKDownloader
import com.chat.base.net.ud.WKProgressManager
import java.io.File
import java.util.Objects

class WKVideoProvider  : WKChatBaseProvider() {

    override fun getPopupList(mMsg: WKMsg): List<PopupMenuItem> {
        val list = super.getPopupList(mMsg)
        if (mMsg.flame == 1) return list
        val saveItem = PopupMenuItem(
            context.getString(R.string.save_img),
            R.mipmap.msg_download,
            object : PopupMenuItem.IClick {
                override fun onClick() {
                    saveVideo(mMsg)
                }
            }
        )
        val insertIndex = list.indexOfFirst { it.text == context.getString(R.string.base_delete) }
            .takeIf { it >= 0 } ?: list.size
        val mutableList = ArrayList(list)
        mutableList.add(insertIndex, saveItem)
        return mutableList
    }

    private fun saveVideo(mMsg: WKMsg) {
        try {
            val json = org.json.JSONObject(mMsg.content)
            val urlVideo = json.optString("url")
            val localPath = json.optString("localPath")
            val saveUrl: String = if (!TextUtils.isEmpty(localPath)) {
                val file = File(localPath)
                if (file.exists() && file.length() > 0L) file.absolutePath else ""
            } else {
                ""
            }
            val loadingDialog = AlertDialog.Builder(context, AlertDialog.ALERT_TYPE_SPINNER).create()
            loadingDialog.show()
            loadingDialog.setMessage("正在保存，请稍候...")
            if (!TextUtils.isEmpty(saveUrl) && !saveUrl.startsWith("http") && !saveUrl.startsWith("HTTP")) {
                val file = File(saveUrl.replace("file:///", ""))
                doSaveVideo(file.absolutePath, loadingDialog)
            } else if (!TextUtils.isEmpty(urlVideo)) {
                val fullUrl = WKApiConfig.image_bUrl + urlVideo
                val fileDir = (context.getExternalFilesDir("video")?.absolutePath
                    ?: "") + "/" + com.chat.base.WKBaseApplication.getInstance().getFileDir() + "/"
                WKFileUtils.getInstance().createFileDir(fileDir)
                val filePath = fileDir + System.currentTimeMillis() + ".mp4"
                WKDownloader.instance.download(fullUrl, filePath, object : WKProgressManager.IProgress {
                    override fun onProgress(tag: Any?, progress: Int) {}
                    override fun onSuccess(tag: Any?, path: String?) {
                        val file = File(path?.replace("file:///", "") ?: "")
                        doSaveVideo(file.absolutePath, loadingDialog)
                    }
                    override fun onFail(tag: Any?, msg: String?) {
                        loadingDialog.dismiss()
                        WKToastUtils.getInstance().showToastNormal(context.getString(R.string.download_err))
                    }
                })
                loadingDialog.setOnCancelListener(DialogInterface.OnCancelListener { dialog ->
                    loadingDialog.dismiss()
                    WKDownloader.instance.cancel(fullUrl)
                })
            } else {
                loadingDialog.dismiss()
                WKToastUtils.getInstance().showToastNormal(context.getString(R.string.download_err))
            }
        } catch (e: Exception) {
            WKToastUtils.getInstance().showToastNormal(context.getString(R.string.download_err))
        }
    }

    private fun doSaveVideo(videoFile: String, loadingDialog: AlertDialog) {
        loadingDialog.dismiss()
        val result = WKFileUtils.getInstance().saveVideoToAlbum(context, videoFile)
        if (result) {
            WKToastUtils.getInstance().showToastNormal(context.getString(R.string.saved_album))
        } else {
            WKToastUtils.getInstance().showToastNormal(context.getString(R.string.download_err))
        }
    }
    override fun getChatViewItem(parentView: ViewGroup, from: WKChatIteMsgFromType): View? {
        return LayoutInflater.from(context).inflate(R.layout.chat_item_video, parentView, false)
    }

    override fun setData(
        adapterPosition: Int,
        parentView: View,
        uiChatMsgItemEntity: WKUIChatMsgItemEntity,
        from: WKChatIteMsgFromType
    ) {
        val gson = Gson();
//        System.out.print("==============uiChatMsgItemEntity=previousMsg="+gson.toJson(uiChatMsgItemEntity.previousMsg))
        System.out.print("==============uiChatMsgItemEntity=Msg=1122=="+gson.toJson(uiChatMsgItemEntity.wkMsg))
//        System.out.print("==============uiChatMsgItemEntity=nextMsg="+gson.toJson(uiChatMsgItemEntity.nextMsg))
        val contentLayout = parentView.findViewById<LinearLayout>(R.id.contentLayout)
//        val imgMsgModel = uiChatMsgItemEntity.wkMsg.baseContentMsgModel as WKImageContent
        val imageView = parentView.findViewById<FilterImageView>(R.id.imageView)
        val msgTimeTv = parentView.findViewById<AppCompatTextView>(R.id.msgTimeTv)
        val video_start = parentView.findViewById<ImageView>(R.id.video_start)
        val blurView = parentView.findViewById<ShapeBlurView>(R.id.blurView)
        setCorners(from, uiChatMsgItemEntity, imageView, blurView)
        val progressTv = parentView.findViewById<TextView>(R.id.progressTv)
        val progressView = parentView.findViewById<CircularProgressView>(R.id.progressView)
        progressView.setProgColor(Theme.colorAccount)
        val imageLayout = parentView.findViewById<View>(R.id.imageLayout)
        val otherLayout = parentView.findViewById<FrameLayout>(R.id.otherLayout)
        val deleteTimer = SecretDeleteTimer(context)
        otherLayout.removeAllViews()
        otherLayout.addView(deleteTimer, LayoutHelper.createFrame(35, 35, Gravity.CENTER))
        contentLayout.gravity =
            if (from == WKChatIteMsgFromType.RECEIVED) Gravity.START else Gravity.END
//        val layoutParams = imageView.layoutParams as FrameLayout.LayoutParams
//        val blurViewLayoutParams = blurView.layoutParams as FrameLayout.LayoutParams
//        val ints = ImageUtils.getInstance()
//            .getImageWidthAndHeightToTalk(imgMsgModel.width, imgMsgModel.height)

        blurView.visibility = if (uiChatMsgItemEntity.wkMsg.flame == 1)
            View.VISIBLE
        else View.GONE
        if (uiChatMsgItemEntity.wkMsg.flame == 1) {
            otherLayout.visibility = View.VISIBLE
            deleteTimer.setSize(35)
            if (uiChatMsgItemEntity.wkMsg.viewedAt > 0 && uiChatMsgItemEntity.wkMsg.flameSecond > 0) {
                deleteTimer.setDestroyTime(
                    uiChatMsgItemEntity.wkMsg.clientMsgNO,
                    uiChatMsgItemEntity.wkMsg.flameSecond,
                    uiChatMsgItemEntity.wkMsg.viewedAt,
                    false
                )
            }
        } else {
            otherLayout.visibility = View.GONE
        }
        try {
            val json = org.json.JSONObject(uiChatMsgItemEntity.wkMsg.content)
            var cover = json.optString("cover")
            var url_video = json.optString("url")
            var second = json.optString("second")
            if (!TextUtils.isEmpty(cover)){
                var url = WKApiConfig.image_bUrl+cover
                System.out.print("===============url==="+url+"====second=="+second)
                Glide.with(context).load(url)
                    .into(imageView)
                if (!TextUtils.isEmpty(second)){
                    msgTimeTv.text= DhUtils.getTimeBySeconds(second.toInt())
                }else{
                    msgTimeTv.text="00:01"
                }
                imageLayout.visibility= View.VISIBLE
                imageView.setOnClickListener(object : View.OnClickListener{
                    override fun onClick(p0: View?) {
                        val intent = Intent(context, PlayVideoActivity::class.java)
                        intent.putExtra("coverImg", url)
                        intent.putExtra("url",WKApiConfig.image_bUrl+url_video)
                        intent.putExtra("title", "视频")
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }
                })
                video_start.setOnClickListener(object : View.OnClickListener{
                    override fun onClick(p0: View?) {
                        val intent = Intent(context, PlayVideoActivity::class.java)
                        intent.putExtra("coverImg", url)
                        intent.putExtra("url",WKApiConfig.image_bUrl+url_video)
                        intent.putExtra("title", "视频")
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }
                })
            }else{
                    var coverLocalPath = json.optString("coverLocalPath")
                    var path = json.optString("localPath")
                System.out.print("===============url==localPath="+path+"====coverLocalPath=="+coverLocalPath)
                    if (!TextUtils.isEmpty(coverLocalPath)){
                        var file1= File(coverLocalPath)
                        var file2= File(path)
                        Glide.with(context).load(file1)
                            .into(imageView)
                        imageLayout.visibility= View.VISIBLE
                        imageView.setOnClickListener(object : View.OnClickListener{
                            override fun onClick(p0: View?) {
                                val intent = Intent(context, PlayVideoActivity::class.java)
//                                intent.putExtra("coverImg", url)
                                intent.putExtra("url",file2.path)
                                intent.putExtra("title", "视频")
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                            }
                        })
                        video_start.setOnClickListener(object : View.OnClickListener{
                            override fun onClick(p0: View?) {
                                val intent = Intent(context, PlayVideoActivity::class.java)
//                                intent.putExtra("coverImg", url)
                                intent.putExtra("url",file2.path)
                                intent.putExtra("title", "视频")
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                            }
                        })
                    }else{
                        imageLayout.visibility= View.GONE
                    }
            }
        }catch (e: Exception){imageLayout.visibility= View.GONE}
//        val showUrl = getShowURL(uiChatMsgItemEntity)
//        System.out.print("==============showUrl=="+showUrl)
//        GlideUtils.getInstance().showImg(context, showUrl, 300, 300, imageView)

//        val layoutParams1 = imageLayout.layoutParams as LinearLayout.LayoutParams
//        if (uiChatMsgItemEntity.wkMsg.flame == 1) {
//            layoutParams.height = AndroidUtilities.dp(150f)
//            layoutParams.width = AndroidUtilities.dp(150f)
//            blurViewLayoutParams.height = AndroidUtilities.dp(150f)
//            blurViewLayoutParams.width = AndroidUtilities.dp(150f)
//            layoutParams1.height = AndroidUtilities.dp(150f)
//            layoutParams1.width = AndroidUtilities.dp(150f)
//        } else {
//            layoutParams.height = ints[1]
//            layoutParams.width = ints[0]
//            blurViewLayoutParams.height = ints[1]
//            blurViewLayoutParams.width = ints[0]
//            layoutParams1.height = ints[1]
//            layoutParams1.width = ints[0]
//        }
//        imageView.layoutParams = layoutParams
//        blurView.layoutParams = blurViewLayoutParams
////        if (uiChatMsgItemEntity.wkMsg.channelType != WKChannelType.PERSONAL && from != WKChatIteMsgFromType.SEND) {
////            layoutParams1.leftMargin = AndroidUtilities.dp(10f)
////            layoutParams1.rightMargin = AndroidUtilities.dp(10f)
////        }
//        imageLayout.layoutParams = layoutParams1
//
//        //设置上传进度
//        if (TextUtils.isEmpty(imgMsgModel.url)) {
//            WKProgressManager.instance.registerProgress(uiChatMsgItemEntity.wkMsg.clientSeq,
//                object : WKProgressManager.IProgress {
//                    override fun onProgress(tag: Any?, progress: Int) {
//
//                        if (tag is Long) {
//                            if (tag == uiChatMsgItemEntity.wkMsg.clientSeq) {
//                                progressView.progress = progress
//                                progressTv.text =
//                                    String.format("%s%%", progress)
//                                if (progress >= 100) {
//                                    progressTv.visibility = View.GONE
//                                    progressView.visibility = View.GONE
//                                    deleteTimer.visibility = View.VISIBLE
//                                } else {
//                                    progressView.visibility = View.VISIBLE
//                                    progressTv.visibility = View.VISIBLE
//                                    deleteTimer.visibility = View.GONE
//                                }
//                            }
//                        }
//
//                    }
//
//                    override fun onSuccess(tag: Any?, path: String?) {
//                        progressTv.visibility = View.GONE
//                        progressView.visibility = View.GONE
//                        deleteTimer.visibility = View.VISIBLE
//                        if (tag != null) {
//                            WKProgressManager.instance.unregisterProgress(tag)
//                        }
//                    }
//
//                    override fun onFail(tag: Any?, msg: String?) {
//                    }
//
//                })
//        }
//        addLongClick(imageView, uiChatMsgItemEntity)
//        imageView.setOnClickListener {
//            onImageClick(
//                uiChatMsgItemEntity,
//                adapterPosition,
//                imageView,
//                getShowURL(uiChatMsgItemEntity)
//            )
//        }
    }

    override val itemViewType: Int
        get() = WKMsgContentType.WK_VIDEO


    //查看大图
    private fun showImages(mMsg: WKMsg, uri: String, imageView: ImageView) {
        val flame = mMsg.flame
        val list: List<WKUIChatMsgItemEntity> = getAdapter()!!.data
        val imgList: MutableList<ImageView?> = ArrayList()
        val showImgList: MutableList<WKMsg> = ArrayList()
        val tempImgList: MutableList<Any?> = ArrayList()
        if (flame == 1) {
            tempImgList.add(uri)
            imgList.add(imageView)
        } else
            run {
                var i = 0
                val size = list.size
                while (i < size) {
                    if (list[i].wkMsg != null && list[i].wkMsg.type == WKContentType.WK_IMAGE && list[i].wkMsg.remoteExtra.revoke == 0 && list[i].wkMsg.isDeleted == 0 && list[i].wkMsg.flame == 0
                    ) {
                        val showUrl: String = getShowURL(list[i])
                        System.out.print("==============showUrl=="+showUrl)
                        showImgList.add(list[i].wkMsg)
                        val itemView =
                            getAdapter()!!.recyclerView.layoutManager!!.findViewByPosition(i)
                        if (itemView != null) {
                            val imageView1 =
                                itemView.findViewById<ImageView>(R.id.imageView)
                            imgList.add(imageView1)
                        } else imgList.add(null)
                        if (!TextUtils.isEmpty(showUrl)) {
                            tempImgList.add(showUrl)
                        }
                    }
                    i++
                }
            }

        if (tempImgList.isEmpty()) return
        var index = 0
        for (i in tempImgList.indices) {
            if (!TextUtils.isEmpty(uri) && tempImgList[i] != null && tempImgList[i] == uri) {
                index = i
                break
            }
        }
        imageView.tag = flame
        val popupView = WKDialogUtils.getInstance().showImagePopup(
            context,
            mMsg,
            tempImgList,
            imgList,
            imageView,
            index,
            null,
            object : IImgPopupMenu {
                override fun onForward(position: Int) {
                    val mMessageContent = showImgList[position].baseContentMsgModel
                    EndpointManager.getInstance().invoke(
                        EndpointSID.showChooseChatView,
                        ChooseChatMenu(
                            ChatChooseContacts { list1: List<WKChannel>? ->
                                if (!list1.isNullOrEmpty()) {
                                    for (mChannel in list1) {
                                        WKIM.getInstance().msgManager.send(
                                            mMessageContent,
                                            mChannel
                                        )
                                    }
                                    val viewGroup =
                                        (context as Activity).findViewById<View>(android.R.id.content)
                                            .rootView as ViewGroup
                                    Snackbar.make(
                                        viewGroup,
                                        context.getString(R.string.is_forward),
                                        1000
                                    )
                                        .setAction(
                                            ""
                                        ) { }
                                        .show()
                                }
                            },
                            mMessageContent
                        )
                    )
                }

                override fun onFavorite(position: Int) {
                    collect(showImgList[position])
                }

                override fun onShowInChat(position: Int) {
                    (Objects.requireNonNull(getAdapter()) as ChatAdapter).showTipsMsg(
                        showImgList[position].clientMsgNO
                    )
                }
            },
            object : IImagePopupListener {
                override fun onShow() {
                    val adapter = getAdapter() as ChatAdapter
                    adapter.conversationContext.onViewPicture(true)
                }

                override fun onDismiss() {
                    val adapter = getAdapter() as ChatAdapter
                    adapter.conversationContext.onViewPicture(false)
                    WKIM.getInstance().msgManager.removeRefreshMsgListener("show_chat_img")
                    WKIM.getInstance().cmdManager.removeCmdListener("show_chat_img")
                }
            })
        WKIM.getInstance().cmdManager.addCmdListener(
            "show_chat_img"
        ) { cmd: WKCMD ->
            if (!TextUtils.isEmpty(cmd.cmdKey)) {
                if (cmd.cmdKey == WKCMDKeys.wk_messageRevoke) {
                    if (cmd.paramJsonObject != null && cmd.paramJsonObject.has("message_id")) {
                        val msgID = cmd.paramJsonObject.optString("message_id")
                        val mMsg1 =
                            WKIM.getInstance().msgManager.getWithMessageID(msgID)
                        if (mMsg1 != null) {
                            for (msg in showImgList) {
                                if (msg.clientMsgNO == mMsg1.clientMsgNO && popupView != null && popupView.isShow) {
                                    WKToastUtils.getInstance()
                                        .showToast(context.getString(R.string.msg_revoked))
                                    popupView.dismiss()
                                    break
                                }
                            }
                        }
                    }
                }
            }
        }
    }


    private fun collect(mMsg: WKMsg) {
        val jsonObject = JSONObject()
        val mImageContent = mMsg.baseContentMsgModel as WKImageContent
        jsonObject["content"] = WKApiConfig.getShowUrl(mImageContent.url)
        System.out.print("==============showUrl1111=="+WKApiConfig.getShowUrl(mImageContent.url))
        jsonObject["width"] = mImageContent.width
        jsonObject["height"] = mImageContent.height
        val hashMap = HashMap<String, Any>()
        hashMap["type"] = mMsg.type
        var uniqueKey = mMsg.messageID
        if (TextUtils.isEmpty(uniqueKey)) uniqueKey = mMsg.clientMsgNO
        hashMap["unique_key"] = uniqueKey
        if (mMsg.from != null) {
            hashMap["author_uid"] = mMsg.from.channelID
            hashMap["author_name"] = mMsg.from.channelName
        }
        hashMap["payload"] = jsonObject
        hashMap["activity"] = context
        EndpointManager.getInstance().invoke("favorite_add", hashMap)
    }

    private fun onImageClick(
        uiChatMsgItemEntity: WKUIChatMsgItemEntity,
        adapterPosition: Int,
        imageView: ImageView,
        tempShowImgUrl: String
    ) {
        if (uiChatMsgItemEntity.wkMsg.flame == 1 && uiChatMsgItemEntity.wkMsg.viewed == 0) {
            for (i in 0 until getAdapter()!!.data.size) {
                if (getAdapter()!!.data[i].wkMsg.clientMsgNO.equals(uiChatMsgItemEntity.wkMsg.clientMsgNO)) {
                    getAdapter()!!.data[i].wkMsg.viewed = 1
                    getAdapter()!!.data[i].wkMsg.viewedAt =
                        WKTimeUtils.getInstance().currentMills
                    getAdapter()!!.notifyItemChanged(adapterPosition)
                    uiChatMsgItemEntity.wkMsg.viewedAt = getAdapter()!!.data[i].wkMsg.viewedAt
                    WKIM.getInstance().msgManager.updateViewedAt(
                        1,
                        getAdapter()!!.data[i].wkMsg.viewedAt,
                        getAdapter()!!.data[i].wkMsg.clientMsgNO
                    )
                    break
                }
            }

        }
        showImages(
            uiChatMsgItemEntity.wkMsg,
            tempShowImgUrl,
            imageView
        )

    }

    private fun getShowURL(uiChatMsgItemEntity: WKUIChatMsgItemEntity): String {
        val imgMsgModel = uiChatMsgItemEntity.wkMsg.baseContentMsgModel as WKImageContent
        if (!TextUtils.isEmpty(imgMsgModel.localPath)) {
            val file = File(imgMsgModel.localPath)
            if (file.exists() && file.length() > 0L) {
                System.out.print("================getShowURL=111=="+file.absolutePath)
                return file.absolutePath
            }
        }
        if (!TextUtils.isEmpty(imgMsgModel.url)) {
            System.out.print("================getShowURL=222=="+WKApiConfig.getShowUrl(imgMsgModel.url))
            return WKApiConfig.getShowUrl(imgMsgModel.url)
        }
        return ""
    }
//    private fun getShowURLByVideo(uiChatMsgItemEntity: WKUIChatMsgItemEntity): String {
//        val imgMsgModel = uiChatMsgItemEntity.previousMsg.baseContentMsgModel as
//        if (!TextUtils.isEmpty(imgMsgModel.localPath)) {
//            val file = File(imgMsgModel.localPath)
//            if (file.exists() && file.length() > 0L) {
//                return file.absolutePath
//            }
//        }
//        if (!TextUtils.isEmpty(imgMsgModel.url)) {
//            return WKApiConfig.getShowUrl(imgMsgModel.url)
//        }
//        return ""
//    }

    override fun resetCellListener(
        position: Int,
        parentView: View,
        uiChatMsgItemEntity: WKUIChatMsgItemEntity,
        from: WKChatIteMsgFromType
    ) {
        super.resetCellListener(position, parentView, uiChatMsgItemEntity, from)
        val imageView = parentView.findViewById<FilterImageView>(R.id.imageView)
        addLongClick(imageView, uiChatMsgItemEntity)
    }

    override fun resetCellBackground(
        parentView: View,
        uiChatMsgItemEntity: WKUIChatMsgItemEntity,
        from: WKChatIteMsgFromType
    ) {
        super.resetCellBackground(parentView, uiChatMsgItemEntity, from)
        val imageView = parentView.findViewById<FilterImageView>(R.id.imageView)
        val blurView = parentView.findViewById<ShapeBlurView>(R.id.blurView)
        if (imageView != null && blurView != null) {
            setCorners(from, uiChatMsgItemEntity, imageView, blurView)
        }
    }

    private fun setCorners(
        from: WKChatIteMsgFromType,
        uiChatMsgItemEntity: WKUIChatMsgItemEntity,
        imageView: FilterImageView,
        blurView: ShapeBlurView
    ) {
        imageView.strokeWidth = 0f
        val bgType = getMsgBgType(
            uiChatMsgItemEntity.previousMsg,
            uiChatMsgItemEntity.wkMsg,
            uiChatMsgItemEntity.nextMsg
        )
        if (bgType == WKMsgBgType.center) {
            if (from == WKChatIteMsgFromType.SEND) {
                imageView.setCorners(10, 5, 10, 5)
                blurView.setCornerRadius(
                    AndroidUtilities.dp(10f).toFloat(),
                    AndroidUtilities.dp(5f).toFloat(),
                    AndroidUtilities.dp(10f).toFloat(),
                    AndroidUtilities.dp(5f).toFloat()
                )
            } else {
                imageView.setCorners(5, 10, 5, 10)
                blurView.setCornerRadius(
                    AndroidUtilities.dp(5f).toFloat(),
                    AndroidUtilities.dp(10f).toFloat(),
                    AndroidUtilities.dp(5f).toFloat(),
                    AndroidUtilities.dp(10f).toFloat()
                )
            }
        } else if (bgType == WKMsgBgType.top) {
            if (from == WKChatIteMsgFromType.SEND) {
                imageView.setCorners(10, 10, 10, 5)
                blurView.setCornerRadius(
                    AndroidUtilities.dp(10f).toFloat(),
                    AndroidUtilities.dp(10f).toFloat(),
                    AndroidUtilities.dp(10f).toFloat(),
                    AndroidUtilities.dp(5f).toFloat()
                )
            } else {
                imageView.setCorners(10, 10, 5, 10)
                blurView.setCornerRadius(
                    AndroidUtilities.dp(10f).toFloat(),
                    AndroidUtilities.dp(10f).toFloat(),
                    AndroidUtilities.dp(5f).toFloat(),
                    AndroidUtilities.dp(10f).toFloat()
                )
            }
        } else if (bgType == WKMsgBgType.bottom) {
            if (from == WKChatIteMsgFromType.SEND) {
                imageView.setCorners(10, 5, 10, 10)
                blurView.setCornerRadius(
                    AndroidUtilities.dp(10f).toFloat(),
                    AndroidUtilities.dp(5f).toFloat(),
                    AndroidUtilities.dp(10f).toFloat(),
                    AndroidUtilities.dp(10f).toFloat()
                )
            } else {
                imageView.setCorners(5, 10, 10, 10)
                blurView.setCornerRadius(
                    AndroidUtilities.dp(5f).toFloat(),
                    AndroidUtilities.dp(10f).toFloat(),
                    AndroidUtilities.dp(10f).toFloat(),
                    AndroidUtilities.dp(10f).toFloat()
                )
            }
        } else {
            imageView.setAllCorners(10)
            blurView.setCornerRadius(
                AndroidUtilities.dp(10f).toFloat(),
                AndroidUtilities.dp(10f).toFloat(),
                AndroidUtilities.dp(10f).toFloat(),
                AndroidUtilities.dp(10f).toFloat()
            )
        }
    }
}