package com.chat.uikit.chat.provider

import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.chat.base.act.FilePreviewActivity
import com.chat.base.config.WKApiConfig
import com.chat.base.config.WKConstants
import com.chat.base.msgitem.WKChatBaseProvider
import com.chat.base.msgitem.WKChatIteMsgFromType
import com.chat.base.msgitem.WKUIChatMsgItemEntity
import com.chat.base.net.ud.WKDownloader
import com.chat.base.net.ud.WKProgressManager
import com.chat.uikit.R
import com.google.gson.Gson
import com.luck.picture.lib.utils.ToastUtils
import com.xinbida.wukongim.message.type.WKMsgContentType


class WKFileProvider : WKChatBaseProvider() {
    override fun getChatViewItem(parentView: ViewGroup, from: WKChatIteMsgFromType): View? {
        return LayoutInflater.from(context).inflate(R.layout.chat_item_file, parentView, false)
    }

    override fun setData(
        adapterPosition: Int,
        parentView: View,
        uiChatMsgItemEntity: WKUIChatMsgItemEntity,
        from: WKChatIteMsgFromType
    ) {
        val gson = Gson()
        System.out.print("==============uiChatMsgItemEntity=WKFileProvider==" + gson.toJson(uiChatMsgItemEntity.wkMsg.baseContentMsgModel.encodeMsg()))
        val image = parentView.findViewById<ImageView>(R.id.image)
        val name = parentView.findViewById<TextView>(R.id.name)
        val size = parentView.findViewById<TextView>(R.id.size)
        val all = parentView.findViewById<LinearLayout>(R.id.all)
        var name_res = uiChatMsgItemEntity.wkMsg.baseContentMsgModel.encodeMsg().getString("name")
        if (TextUtils.isEmpty(name_res)) {
            name_res = "文件"
        }
        name.setText(name_res)
        size.setText(uiChatMsgItemEntity.wkMsg.baseContentMsgModel.encodeMsg().getString("size"))

        try {
            System.out.print("=====================localPath==url_res==111")
            val url_res = WKApiConfig.image_bUrl + uiChatMsgItemEntity.wkMsg.baseContentMsgModel.encodeMsg().getString("url")
            System.out.print("=====================localPath==url_res==" + url_res)
            if (TextUtils.isEmpty(url_res)) {
                val localPath = uiChatMsgItemEntity.wkMsg.baseContentMsgModel.encodeMsg().getString("localPath")
                System.out.print("=====================localPath==" + "file://" + localPath)
                all.setOnClickListener {
                    FilePreviewActivity.launch(localPath, null, context)
                }
            } else {
                all.setOnClickListener {
                    val fileName = name_res ?: "文件"
                    val savePath = WKConstants.chatDownloadFileDir + fileName
                    val downloadUrl = url_res

                    val dialog = androidx.appcompat.app.AlertDialog.Builder(context)
                        .setTitle("下载中")
                        .setMessage("下载中，请稍候...")
                        .setCancelable(false)
                        .setNegativeButton("取消下载") { d, _ ->
                            WKDownloader.instance.cancel(downloadUrl)
                            d.dismiss()
                            ToastUtils.showToast(context, "已取消下载")
                        }
                        .show()

                    WKDownloader.instance.download(
                        downloadUrl,
                        savePath,
                        object : WKProgressManager.IProgress {
                            override fun onProgress(tag: Any?, progress: Int) {
                                // 可选：更新进度文案
                            }

                            override fun onSuccess(tag: Any?, path: String?) {
                                dialog.dismiss()
                                if (!path.isNullOrEmpty()) {
                                    val msg = "文件已保存到：\n$path\n\n是否打开文件？"
                                    androidx.appcompat.app.AlertDialog.Builder(context)
                                        .setTitle("下载完成")
                                        .setMessage(msg)
                                        .setNegativeButton("查看保存位置") { d, _ ->
                                            d.dismiss()
                                            val dirPath = java.io.File(path).parent
                                            if (!dirPath.isNullOrEmpty()) {
                                                com.chat.base.act.FileListActivity.launch(dirPath, path, context)
                                            } else {
                                                ToastUtils.showToast(context, path)
                                            }
                                        }
                                        .setPositiveButton("打开文件") { d, _ ->
                                            d.dismiss()
                                            FilePreviewActivity.launch(path, fileName, context)
                                        }
                                        .show()
                                } else {
                                    ToastUtils.showToast(context, "下载完成，但文件路径为空")
                                }
                            }

                            override fun onFail(tag: Any?, msg: String?) {
                                dialog.dismiss()
                                ToastUtils.showToast(context, "下载失败：$msg")
                            }
                        }
                    )
                }
            }
        } catch (e: Exception) {
            val localPath = uiChatMsgItemEntity.wkMsg.baseContentMsgModel.encodeMsg().getString("coverLocalPath")
            System.out.print("=====================localPath==222333==" + localPath)
            all.setOnClickListener {
                FilePreviewActivity.launch(localPath, null, context)
            }
        }
        addLongClick(all, uiChatMsgItemEntity)
    }

    override val itemViewType: Int
        get() = WKMsgContentType.WK_FILE

    override fun resetCellListener(
        position: Int,
        parentView: View,
        uiChatMsgItemEntity: WKUIChatMsgItemEntity,
        from: WKChatIteMsgFromType
    ) {
        super.resetCellListener(position, parentView, uiChatMsgItemEntity, from)
//        val imageView = parentView.findViewById<FilterImageView>(R.id.imageView)
//        addLongClick(imageView, uiChatMsgItemEntity)
    }

    override fun resetCellBackground(
        parentView: View,
        uiChatMsgItemEntity: WKUIChatMsgItemEntity,
        from: WKChatIteMsgFromType
    ) {
        super.resetCellBackground(parentView, uiChatMsgItemEntity, from)
//        val imageView = parentView.findViewById<FilterImageView>(R.id.imageView)
//        val blurView = parentView.findViewById<ShapeBlurView>(R.id.blurView)
//        if (imageView != null && blurView != null) {
//            setCorners(from, uiChatMsgItemEntity, imageView, blurView)
//        }
    }

}
