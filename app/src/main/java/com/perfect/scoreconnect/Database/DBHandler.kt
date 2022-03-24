package com.perfect.scoreconnect.Database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper
import android.provider.BaseColumns
import android.util.Log
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ACCOUNT_RISK_TYPE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ACC_HOLDER_NAME
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ACC_LOAN_NUMBER
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ACTION_DURATION
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ACTION_MODE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ACTION_REQ_NOTICE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ACTION_REQ_SITE_VISIT
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ACTION_SUB_MODULE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ACTION_TIME
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_AGENT_NOTE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_AGENT_NOTE_TYPE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_ACCOUNT_RISK_TYPE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_ACC_HOLDER_NAME
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_ACC_LOAN_NUMBER
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_ACTION_DURATION
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_ACTION_MODE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_ACTION_REQ_NOTICE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_ACTION_REQ_SITE_VISIT
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_ACTION_SUB_MODULE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_ACTION_TIME
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_CALL_STATUS
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_COLLECTION_AMOUNT
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_CUSTOMER_MESSAGE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_CUS_LOC_LANDMARK1
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_CUS_LOC_LANDMARK2
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_CUS_LOC_LATITUDE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_CUS_LOC_LONGITUDE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_CUS_LOC_NAME
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_FK_ACCOUNT
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_FK_OD_MON_USERS
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_LANDMARK_IMG
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_NEXT_ACTION_DATE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_REMARKS_BY_PARTY
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_REMARKS_BY_USER
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_REMARK_MODE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_REMARK_TYPE_PARTY
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_REMARK_TYPE_USER
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_SAVE_NOTE_PARTY
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_SAVE_NOTE_USER
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_SEND_ACKNO
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_TRANS_DATE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_ARCH_VOICE_NOTE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_BALANCE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_BRANCH_CODE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_BRANCH_NAME
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_CALL_STATUS
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_COLLECTION_AMOUNT
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_CUSTOMER_MESSAGE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_CUSTOMER_NAME
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_CUSTOMER_NOTE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_CUSTOMER_NOTE_TYPE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_CUS_ADDRESS
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_CUS_LOC_LANDMARK1
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_CUS_LOC_LANDMARK2
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_CUS_LOC_LATITUDE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_CUS_LOC_LONGITUDE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_CUS_LOC_NAME
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_DUE_DATE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_EMAIL
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_FK_ACCOUNT
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_FK_ACC_NO
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_FK_OD_MON_USERS
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_INTEREST
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_LANDMARK_IMG
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_LOAN_NUMBER
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_MOB_NUMBER
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_NEXT_ACTION_DATE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_OD_STATUS
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_MEMBER_NUMB
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_PENAL_INTEREST
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_PENDING_INST
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_PERIOD
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_PRN_DUE_AMOUNT
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_REMARKS_BY_PARTY
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_REMARKS_BY_USER
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_REMARK_MODE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_REMARK_TYPE_PARTY
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_REMARK_TYPE_USER
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_SANCTION_AMOUNT
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_SAVE_NOTE_PARTY
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_SAVE_NOTE_USER
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_SEND_ACKNO
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_START_DATE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_SUB_MODULE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_TAX_AMOUNT
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_TOTAL_DUE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_TOTAL_EXP
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_TRANS_DATE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_TYPE_CODE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_TYPE_NAME
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.COLUMN_VOICE_NOTE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.TABLE_NAME_ARCH_SITE_VISIT
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.TABLE_NAME_OFFLINE
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.TABLE_NAME_SITE_VISIT
import com.perfect.scoreconnect.Database.DBHandler.DBContract.CustomerEntry.Companion.TABLE_NOTE_HISTORY
import com.perfect.scoreconnect.Model.AccountModel
import com.perfect.scoreconnect.Model.NoteModel
import com.perfect.scoreconnect.Model.SiteVisitModel


class
 DBHandler (context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    object DBContract {
        class CustomerEntry : BaseColumns {
            companion object {
                //CUSTOMER DETAILS TABLE
                const val TABLE_NAME_OFFLINE       = "offlinetable"
                const val COLUMN_BRANCH_CODE       = "branchcode"
                const val COLUMN_BRANCH_NAME       = "branchname"
                const val COLUMN_CUSTOMER_NAME     = "cusname"
                const val COLUMN_CUS_ADDRESS       = "cusaddress"
                const val COLUMN_MOB_NUMBER        = "mobilenumber"
                const val COLUMN_EMAIL             = "email"
                const val COLUMN_SUB_MODULE        = "submodule"
                const val COLUMN_FK_ACC_NO         = "fkaccountno"
                const val COLUMN_LOAN_NUMBER       = "loannumber"
                const val COLUMN_START_DATE        = "startdate"
                const val COLUMN_DUE_DATE          = "duedate"
                const val COLUMN_PERIOD            = "period"
                const val COLUMN_SANCTION_AMOUNT   = "sanctionamount"
                const val COLUMN_BALANCE           = "balance"
                const val COLUMN_PRN_DUE_AMOUNT    = "prndueamount"
                const val COLUMN_PENDING_INST      = "pendinginst"
                const val COLUMN_INTEREST          = "interest"
                const val COLUMN_PENAL_INTEREST    = "penalinterest"
                const val COLUMN_TOTAL_EXP         = "totalexp"
                const val COLUMN_TAX_AMOUNT        = "taxamount"
                const val COLUMN_TOTAL_DUE         = "totaldue"
                const val COLUMN_TYPE_NAME         = "typename"
                const val COLUMN_TYPE_CODE         = "typecode"
                const val COLUMN_OD_STATUS         = "odstatus"
                const val COLUMN_MEMBER_NUMB       = "membernumb"

                const val TABLE_NAME_SITE_VISIT         = "sitevisittable"
                const val COLUMN_ACC_HOLDER_NAME        = "cusname"
                const val COLUMN_ACC_LOAN_NUMBER        = "loannumber"
                const val COLUMN_FK_OD_MON_USERS        = "fkodmonusers"
                const val COLUMN_TRANS_DATE             = "transdate"
                const val COLUMN_ACTION_SUB_MODULE      = "submodule"
                const val COLUMN_FK_ACCOUNT             = "fkaccount"
                const val COLUMN_REMARKS_BY_PARTY       = "remarksbyparty"
                const val COLUMN_REMARKS_BY_USER        = "remarksbyuser"
                const val COLUMN_NEXT_ACTION_DATE       = "nextactiondate"
                const val COLUMN_ACTION_MODE            = "actionmode"
                const val COLUMN_ACTION_REQ_NOTICE      = "actionreqnotice"
                const val COLUMN_ACTION_REQ_SITE_VISIT  = "actionreqsitevisit"
                const val COLUMN_ACTION_TIME            = "actiontime"
                const val COLUMN_ACTION_DURATION        = "actionduration"
                const val COLUMN_CALL_STATUS            = "callstatus"
                const val COLUMN_LANDMARK_IMG           = "landmarkimg"
                const val COLUMN_VOICE_NOTE             = "voicenote"
                const val COLUMN_ACCOUNT_RISK_TYPE      = "accountrisktype"
                const val COLUMN_COLLECTION_AMOUNT      = "collectionamount"
                const val COLUMN_CUS_LOC_LONGITUDE      = "cusloclongitude"
                const val COLUMN_CUS_LOC_LATITUDE       = "cusloclatitude"
                const val COLUMN_CUS_LOC_NAME           = "cuslocname"
                const val COLUMN_CUS_LOC_LANDMARK1      = "cusloclandmark1"
                const val COLUMN_CUS_LOC_LANDMARK2      = "cusloclandmark2"
                const val COLUMN_SEND_ACKNO             = "sendackno"
                const val COLUMN_CUSTOMER_MESSAGE       = "customermessage"
                const val COLUMN_SAVE_NOTE_PARTY        = "savenoteparty"
                const val COLUMN_SAVE_NOTE_USER         = "savenoteuser"
                const val COLUMN_REMARK_TYPE_PARTY      = "remarktypeparty"
                const val COLUMN_REMARK_TYPE_USER       = "remarktypeuser"
                const val COLUMN_REMARK_MODE            = "remarkmode"

                const val TABLE_NAME_ARCH_SITE_VISIT         = "archsitevisittable"
                const val COLUMN_ARCH_ACC_HOLDER_NAME        = "cusname"
                const val COLUMN_ARCH_ACC_LOAN_NUMBER        = "loannumber"
                const val COLUMN_ARCH_FK_OD_MON_USERS        = "fkodmonusers"
                const val COLUMN_ARCH_TRANS_DATE             = "transdate"
                const val COLUMN_ARCH_ACTION_SUB_MODULE      = "submodule"
                const val COLUMN_ARCH_FK_ACCOUNT             = "fkaccount"
                const val COLUMN_ARCH_REMARKS_BY_PARTY       = "remarksbyparty"
                const val COLUMN_ARCH_REMARKS_BY_USER        = "remarksbyuser"
                const val COLUMN_ARCH_NEXT_ACTION_DATE       = "nextactiondate"
                const val COLUMN_ARCH_ACTION_MODE            = "actionmode"
                const val COLUMN_ARCH_ACTION_REQ_NOTICE      = "actionreqnotice"
                const val COLUMN_ARCH_ACTION_REQ_SITE_VISIT  = "actionreqsitevisit"
                const val COLUMN_ARCH_ACTION_TIME            = "actiontime"
                const val COLUMN_ARCH_ACTION_DURATION        = "actionduration"
                const val COLUMN_ARCH_CALL_STATUS            = "callstatus"
                const val COLUMN_ARCH_LANDMARK_IMG           = "landmarkimg"
                const val COLUMN_ARCH_VOICE_NOTE             = "voicenote"
                const val COLUMN_ARCH_ACCOUNT_RISK_TYPE      = "accountrisktype"
                const val COLUMN_ARCH_COLLECTION_AMOUNT      = "collectionamount"
                const val COLUMN_ARCH_CUS_LOC_LONGITUDE      = "cusloclongitude"
                const val COLUMN_ARCH_CUS_LOC_LATITUDE       = "cusloclatitude"
                const val COLUMN_ARCH_CUS_LOC_NAME           = "cuslocname"
                const val COLUMN_ARCH_CUS_LOC_LANDMARK1      = "cusloclandmark1"
                const val COLUMN_ARCH_CUS_LOC_LANDMARK2      = "cusloclandmark2"
                const val COLUMN_ARCH_SEND_ACKNO             = "sendackno"
                const val COLUMN_ARCH_CUSTOMER_MESSAGE       = "customermessage"
                const val COLUMN_ARCH_SAVE_NOTE_PARTY        = "savenoteparty"
                const val COLUMN_ARCH_SAVE_NOTE_USER         = "savenoteuser"
                const val COLUMN_ARCH_REMARK_TYPE_PARTY      = "remarktypeparty"
                const val COLUMN_ARCH_REMARK_TYPE_USER       = "remarktypeuser"
                const val COLUMN_ARCH_REMARK_MODE            = "remarkmode"

                const val TABLE_NOTE_HISTORY                 = "NoteHistorytable"
                const val COLUMN_AGENT_NOTE                  = "AgentNote"
                const val COLUMN_CUSTOMER_NOTE               = "CustomerNote"
                const val COLUMN_AGENT_NOTE_TYPE             = "AgentNoteType"
                const val COLUMN_CUSTOMER_NOTE_TYPE          = "CustomerNoteType"


            }
        }
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val SQL_CREATE_ENTRIES =
            "CREATE TABLE " + TABLE_NAME_OFFLINE + " (" +
                    COLUMN_BRANCH_CODE + " TEXT," +
                    COLUMN_BRANCH_NAME + " TEXT," +
                    COLUMN_CUSTOMER_NAME + " TEXT," +
                    COLUMN_CUS_ADDRESS + " TEXT," +
                    COLUMN_MOB_NUMBER + " TEXT," +
                    COLUMN_EMAIL + " TEXT," +
                    COLUMN_SUB_MODULE + " TEXT," +
                    COLUMN_FK_ACC_NO + " TEXT," +
                    COLUMN_LOAN_NUMBER + " TEXT," +
                    COLUMN_START_DATE + " TEXT," +
                    COLUMN_DUE_DATE + " TEXT," +
                    COLUMN_PERIOD + " TEXT," +
                    COLUMN_SANCTION_AMOUNT + " TEXT," +
                    COLUMN_BALANCE + " TEXT," +
                    COLUMN_PRN_DUE_AMOUNT + " TEXT," +
                    COLUMN_PENDING_INST + " TEXT," +
                    COLUMN_INTEREST + " TEXT," +
                    COLUMN_PENAL_INTEREST + " TEXT," +
                    COLUMN_TOTAL_EXP + " TEXT," +
                    COLUMN_TAX_AMOUNT + " TEXT," +
                    COLUMN_TOTAL_DUE + " TEXT," +
                    COLUMN_TYPE_NAME + " TEXT,"+
                    COLUMN_TYPE_CODE + " TEXT,"+
                    COLUMN_OD_STATUS + " TEXT,"+
                    COLUMN_MEMBER_NUMB + " TEXT)"
        db?.execSQL(SQL_CREATE_ENTRIES)

        val SQL_CREATE_ACTION_ENTRIES =
            "CREATE TABLE " + TABLE_NAME_SITE_VISIT + " (" +
                    COLUMN_ACC_HOLDER_NAME          + " TEXT," +
                    COLUMN_ACC_LOAN_NUMBER          + " TEXT," +
                    COLUMN_FK_OD_MON_USERS          + " TEXT," +
                    COLUMN_TRANS_DATE               + " TEXT," +
                    COLUMN_ACTION_SUB_MODULE        + " TEXT," +
                    COLUMN_FK_ACCOUNT               + " TEXT," +
                    COLUMN_REMARKS_BY_PARTY         + " TEXT," +
                    COLUMN_REMARKS_BY_USER          + " TEXT," +
                    COLUMN_NEXT_ACTION_DATE         + " TEXT," +
                    COLUMN_ACTION_MODE              + " TEXT," +
                    COLUMN_ACTION_REQ_NOTICE        + " TEXT," +
                    COLUMN_ACTION_REQ_SITE_VISIT    + " TEXT," +
                    COLUMN_ACTION_TIME              + " TEXT," +
                    COLUMN_ACTION_DURATION          + " TEXT," +
                    COLUMN_CALL_STATUS              + " TEXT," +
                    COLUMN_LANDMARK_IMG             + " TEXT," +
                    COLUMN_VOICE_NOTE               + " TEXT," +
                    COLUMN_ACCOUNT_RISK_TYPE        + " TEXT," +
                    COLUMN_COLLECTION_AMOUNT        + " TEXT," +
                    COLUMN_CUS_LOC_LONGITUDE        + " TEXT," +
                    COLUMN_CUS_LOC_LATITUDE         + " TEXT," +
                    COLUMN_CUS_LOC_NAME             + " TEXT," +
                    COLUMN_CUS_LOC_LANDMARK1        + " TEXT," +
                    COLUMN_CUS_LOC_LANDMARK2        + " TEXT,"+
                    COLUMN_SEND_ACKNO               + " TEXT,"+
                    COLUMN_CUSTOMER_MESSAGE         + " TEXT,"+
                    COLUMN_SAVE_NOTE_USER           + " TEXT," +
                    COLUMN_SAVE_NOTE_PARTY          + " TEXT," +
                    COLUMN_REMARK_TYPE_USER         + " TEXT,"+
                    COLUMN_REMARK_TYPE_PARTY        + " TEXT,"+
                    COLUMN_REMARK_MODE              + " TEXT)"





        db?.execSQL(SQL_CREATE_ACTION_ENTRIES)

        val SQL_CREATE_ARCH_ACTION_ENTRIES =
            "CREATE TABLE " + TABLE_NAME_ARCH_SITE_VISIT + " (" +
                    COLUMN_ARCH_ACC_HOLDER_NAME          + " TEXT," +
                    COLUMN_ARCH_ACC_LOAN_NUMBER          + " TEXT," +
                    COLUMN_ARCH_FK_OD_MON_USERS          + " TEXT," +
                    COLUMN_ARCH_TRANS_DATE               + " TEXT," +
                    COLUMN_ARCH_ACTION_SUB_MODULE        + " TEXT," +
                    COLUMN_ARCH_FK_ACCOUNT               + " TEXT," +
                    COLUMN_ARCH_REMARKS_BY_PARTY         + " TEXT," +
                    COLUMN_ARCH_REMARKS_BY_USER          + " TEXT," +
                    COLUMN_ARCH_NEXT_ACTION_DATE         + " TEXT," +
                    COLUMN_ARCH_ACTION_MODE              + " TEXT," +
                    COLUMN_ARCH_ACTION_REQ_NOTICE        + " TEXT," +
                    COLUMN_ARCH_ACTION_REQ_SITE_VISIT    + " TEXT," +
                    COLUMN_ARCH_ACTION_TIME              + " TEXT," +
                    COLUMN_ARCH_ACTION_DURATION          + " TEXT," +
                    COLUMN_ARCH_CALL_STATUS              + " TEXT," +
                    COLUMN_ARCH_LANDMARK_IMG             + " TEXT," +
                    COLUMN_ARCH_VOICE_NOTE               + " TEXT," +
                    COLUMN_ARCH_ACCOUNT_RISK_TYPE        + " TEXT," +
                    COLUMN_ARCH_COLLECTION_AMOUNT        + " TEXT," +
                    COLUMN_ARCH_CUS_LOC_LONGITUDE        + " TEXT," +
                    COLUMN_ARCH_CUS_LOC_LATITUDE         + " TEXT," +
                    COLUMN_ARCH_CUS_LOC_NAME             + " TEXT," +
                    COLUMN_ARCH_CUS_LOC_LANDMARK1        + " TEXT," +
                    COLUMN_ARCH_CUS_LOC_LANDMARK2        + " TEXT,"+
                    COLUMN_ARCH_SEND_ACKNO               + " TEXT,"+
                    COLUMN_ARCH_CUSTOMER_MESSAGE         + " TEXT,"+
                    COLUMN_ARCH_SAVE_NOTE_USER           + " TEXT," +
                    COLUMN_ARCH_SAVE_NOTE_PARTY          + " TEXT," +
                    COLUMN_ARCH_REMARK_TYPE_USER         + " TEXT,"+
                    COLUMN_ARCH_REMARK_TYPE_PARTY        + " TEXT,"+
                    COLUMN_ARCH_REMARK_MODE              + " TEXT)"

        db?.execSQL(SQL_CREATE_ARCH_ACTION_ENTRIES)


        val SQL_CREATE_TABLE_NOTE_HISTORY =
            "CREATE TABLE " + TABLE_NOTE_HISTORY  + " (" +
                    COLUMN_AGENT_NOTE             + " TEXT," +
                    COLUMN_CUSTOMER_NOTE          + " TEXT," +
                    COLUMN_AGENT_NOTE_TYPE        + " TEXT," +
                    COLUMN_CUSTOMER_NOTE_TYPE     + " TEXT)"

        db?.execSQL(SQL_CREATE_TABLE_NOTE_HISTORY)



    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {

        try {
            db?.execSQL("DROP TABLE IF EXISTS "+ TABLE_NAME_OFFLINE)
            db?.execSQL("DROP TABLE IF EXISTS "+ TABLE_NAME_SITE_VISIT)
            db?.execSQL("DROP TABLE IF EXISTS "+ TABLE_NAME_ARCH_SITE_VISIT)
            db?.execSQL("DROP TABLE IF EXISTS "+ TABLE_NOTE_HISTORY)
            onCreate(db)
        }catch (e : Exception){
            Log.e("DBHANDLER","Exception  317   "+e.toString())
        }

    }

    override fun onDowngrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        super.onDowngrade(db, oldVersion, newVersion)
    }

    @Throws(SQLiteConstraintException::class)
    fun insertCustomer(user: AccountModel):Boolean {
        val db = writableDatabase
        val values = ContentValues()
        values.put(COLUMN_BRANCH_CODE,      user.branchcode)
        values.put(COLUMN_BRANCH_NAME,      user.branchname)
        values.put(COLUMN_CUSTOMER_NAME,    user.cusname)
        values.put(COLUMN_CUS_ADDRESS,      user.cusaddress)
        values.put(COLUMN_MOB_NUMBER,       user.mobilenumber)
        values.put(COLUMN_EMAIL,            user.email)
        values.put(COLUMN_SUB_MODULE,       user.submodule)
        values.put(COLUMN_FK_ACC_NO,        user.fkaccountno)
        values.put(COLUMN_LOAN_NUMBER,      user.loannumber)
        values.put(COLUMN_START_DATE,       user.startdate)
        values.put(COLUMN_DUE_DATE,         user.duedate)
        values.put(COLUMN_PERIOD,           user.period)
        values.put(COLUMN_SANCTION_AMOUNT,  user.sanctionamount)
        values.put(COLUMN_BALANCE,          user.balance)
        values.put(COLUMN_PRN_DUE_AMOUNT,   user.prndueamount)
        values.put(COLUMN_PENDING_INST,     user.pendinginst)
        values.put(COLUMN_INTEREST,         user.interest)
        values.put(COLUMN_PENAL_INTEREST,   user.penalinterest)
        values.put(COLUMN_TOTAL_EXP,        user.totalexp)
        values.put(COLUMN_TAX_AMOUNT,       user.taxamount)
        values.put(COLUMN_TOTAL_DUE,        user.totaldue)
        values.put(COLUMN_TYPE_NAME,        user.typename)
        values.put(COLUMN_TYPE_CODE,        user.typecode)
        values.put(COLUMN_OD_STATUS,        user.odstatus)
        values.put(COLUMN_MEMBER_NUMB,      user.membernumb)
        val newRowId = db.insert(TABLE_NAME_OFFLINE,null,values)
        return true
    }

    @Throws(SQLiteConstraintException::class)
    fun insertNote(note: NoteModel):Boolean {

        val db = writableDatabase
        val values = ContentValues()
        values.put(COLUMN_AGENT_NOTE,            note.agentnote)
        values.put(COLUMN_CUSTOMER_NOTE,         note.customernote)
        values.put(COLUMN_AGENT_NOTE_TYPE,       note.agentnotetype)
        values.put(COLUMN_CUSTOMER_NOTE_TYPE,    note.customernotetype)
        val newRowId = db.insert(TABLE_NOTE_HISTORY,null,values)
        return true

    }

    fun readAllUsers(): ArrayList<AccountModel> {
        val users = ArrayList<AccountModel>()
        val db = writableDatabase
        var cursor: Cursor? = null
        try {
            cursor = db.rawQuery("select * from " + TABLE_NAME_OFFLINE ,null)
        }
        catch (e: SQLiteException) {
            return ArrayList()
        }
        var branchcode      : String
        var branchname      : String
        var cusname         : String
        var cusaddress      : String
        var mobilenumber    : String
        var email           : String
        var submodule       : String
        var fkaccountno     : String
        var loannumber      : String
        var startdate       : String
        var duedate         : String
        var period          : String
        var sanctionamount  : String
        var balance         : String
        var prndueamount    : String
        var pendinginst     : String
        var interest        : String
        var penalinterest   : String
        var totalexp        : String
        var taxamount       : String
        var totaldue        : String
        var typename        : String
        var typecode        : String
        var odstatus        : String
        var membernumb      : String

        if (cursor!!.moveToFirst()) {
            while (!cursor.isAfterLast){
                branchcode      = cursor.getString(cursor.getColumnIndex(COLUMN_BRANCH_CODE))
                branchname      = cursor.getString(cursor.getColumnIndex(COLUMN_BRANCH_NAME))
                cusname         = cursor.getString(cursor.getColumnIndex(COLUMN_CUSTOMER_NAME))
                cusaddress      = cursor.getString(cursor.getColumnIndex(COLUMN_CUS_ADDRESS))
                mobilenumber    = cursor.getString(cursor.getColumnIndex(COLUMN_MOB_NUMBER))
                email           = cursor.getString(cursor.getColumnIndex(COLUMN_EMAIL))
                submodule       = cursor.getString(cursor.getColumnIndex(COLUMN_SUB_MODULE))
                fkaccountno     = cursor.getString(cursor.getColumnIndex(COLUMN_FK_ACC_NO))
                loannumber      = cursor.getString(cursor.getColumnIndex(COLUMN_LOAN_NUMBER))
                startdate       = cursor.getString(cursor.getColumnIndex(COLUMN_START_DATE))
                duedate         = cursor.getString(cursor.getColumnIndex(COLUMN_DUE_DATE))
                period          = cursor.getString(cursor.getColumnIndex(COLUMN_PERIOD))
                sanctionamount  = cursor.getString(cursor.getColumnIndex(COLUMN_SANCTION_AMOUNT))
                balance         = cursor.getString(cursor.getColumnIndex(COLUMN_BALANCE))
                prndueamount    = cursor.getString(cursor.getColumnIndex(COLUMN_PRN_DUE_AMOUNT))
                pendinginst     = cursor.getString(cursor.getColumnIndex(COLUMN_PENDING_INST))
                interest        = cursor.getString(cursor.getColumnIndex(COLUMN_INTEREST))
                penalinterest   = cursor.getString(cursor.getColumnIndex(COLUMN_PENAL_INTEREST))
                totalexp        = cursor.getString(cursor.getColumnIndex(COLUMN_TOTAL_EXP))
                taxamount       = cursor.getString(cursor.getColumnIndex(COLUMN_TAX_AMOUNT))
                totaldue        = cursor.getString(cursor.getColumnIndex(COLUMN_TOTAL_DUE))
                typename        = cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_NAME))
                typecode        = cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_CODE))
                odstatus        = cursor.getString(cursor.getColumnIndex(COLUMN_OD_STATUS))
                membernumb      = cursor.getString(cursor.getColumnIndex(COLUMN_MEMBER_NUMB))
                users.add(AccountModel(branchcode, branchname, cusname, cusaddress, mobilenumber, email, submodule, fkaccountno, loannumber,
                    startdate, duedate, period, sanctionamount, balance, prndueamount, pendinginst, interest, penalinterest, totalexp, taxamount, totaldue,
                    typename,typecode,odstatus,membernumb))
                cursor.moveToNext()
            }
        }
        return users
    }

    fun getFitlerFullODData(strModule: String, strODStatus: String ): ArrayList<AccountModel> {
        val users = ArrayList<AccountModel>()
        val db = writableDatabase
        var cursor: Cursor? = null
        try {
            val q = "Select * FROM $TABLE_NAME_OFFLINE WHERE $COLUMN_SUB_MODULE='$strModule';"
            val q1 = "Select * FROM $TABLE_NAME_OFFLINE WHERE $COLUMN_SUB_MODULE='$strModule' AND $COLUMN_OD_STATUS='$strODStatus' ;"
            cursor = db.rawQuery(q1,null)
        }
        catch (e: SQLiteException) {
            return ArrayList()
        }
        var branchcode      : String
        var branchname      : String
        var cusname         : String
        var cusaddress      : String
        var mobilenumber    : String
        var email           : String
        var submodule       : String
        var fkaccountno     : String
        var loannumber      : String
        var startdate       : String
        var duedate         : String
        var period          : String
        var sanctionamount  : String
        var balance         : String
        var prndueamount    : String
        var pendinginst     : String
        var interest        : String
        var penalinterest   : String
        var totalexp        : String
        var taxamount       : String
        var totaldue        : String
        var typename        : String
        var typecode        : String
        var odstatus        : String
        var membernumb      : String

        if (cursor!!.moveToFirst()) {
            while (!cursor.isAfterLast){
                branchcode      = cursor.getString(cursor.getColumnIndex(COLUMN_BRANCH_CODE))
                branchname      = cursor.getString(cursor.getColumnIndex(COLUMN_BRANCH_NAME))
                cusname         = cursor.getString(cursor.getColumnIndex(COLUMN_CUSTOMER_NAME))
                cusaddress      = cursor.getString(cursor.getColumnIndex(COLUMN_CUS_ADDRESS))
                mobilenumber    = cursor.getString(cursor.getColumnIndex(COLUMN_MOB_NUMBER))
                email           = cursor.getString(cursor.getColumnIndex(COLUMN_EMAIL))
                submodule       = cursor.getString(cursor.getColumnIndex(COLUMN_SUB_MODULE))
                fkaccountno     = cursor.getString(cursor.getColumnIndex(COLUMN_FK_ACC_NO))
                loannumber      = cursor.getString(cursor.getColumnIndex(COLUMN_LOAN_NUMBER))
                startdate       = cursor.getString(cursor.getColumnIndex(COLUMN_START_DATE))
                duedate         = cursor.getString(cursor.getColumnIndex(COLUMN_DUE_DATE))
                period          = cursor.getString(cursor.getColumnIndex(COLUMN_PERIOD))
                sanctionamount  = cursor.getString(cursor.getColumnIndex(COLUMN_SANCTION_AMOUNT))
                balance         = cursor.getString(cursor.getColumnIndex(COLUMN_BALANCE))
                prndueamount    = cursor.getString(cursor.getColumnIndex(COLUMN_PRN_DUE_AMOUNT))
                pendinginst     = cursor.getString(cursor.getColumnIndex(COLUMN_PENDING_INST))
                interest        = cursor.getString(cursor.getColumnIndex(COLUMN_INTEREST))
                penalinterest   = cursor.getString(cursor.getColumnIndex(COLUMN_PENAL_INTEREST))
                totalexp        = cursor.getString(cursor.getColumnIndex(COLUMN_TOTAL_EXP))
                taxamount       = cursor.getString(cursor.getColumnIndex(COLUMN_TAX_AMOUNT))
                totaldue        = cursor.getString(cursor.getColumnIndex(COLUMN_TOTAL_DUE))
                typename        = cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_NAME))
                typecode        = cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_CODE))
                odstatus        = cursor.getString(cursor.getColumnIndex(COLUMN_OD_STATUS))
                membernumb      = cursor.getString(cursor.getColumnIndex(COLUMN_MEMBER_NUMB))
                users.add(AccountModel(branchcode, branchname, cusname, cusaddress, mobilenumber, email, submodule, fkaccountno, loannumber,
                    startdate, duedate, period, sanctionamount, balance, prndueamount, pendinginst, interest, penalinterest, totalexp, taxamount, totaldue,
                    typename,typecode,odstatus,membernumb))
                cursor.moveToNext()
            }
        }
        return users
    }

    fun getFitlerInstODData(strModule: String, strODStatus: String, strPendingInstalment: String , strOperation: String ): ArrayList<AccountModel> {
        val users = ArrayList<AccountModel>()
        val db = writableDatabase
        var cursor: Cursor? = null
        Log.e("DBHANDLER ","getFitlerInstODData   558  "+strModule+"  "+"  "+strODStatus+"  "+strPendingInstalment+"  "+strOperation)
        try {
           // val q1 = "Select * FROM $TABLE_NAME_OFFLINE WHERE $COLUMN_SUB_MODULE='$strModule' AND $COLUMN_OD_STATUS='$strODStatus' AND $COLUMN_PENDING_INST $strOperation'$strPendingInstalment' ;"
            val q1 = "Select * FROM $TABLE_NAME_OFFLINE WHERE $COLUMN_SUB_MODULE='$strModule' AND $COLUMN_OD_STATUS='$strODStatus' AND CAST($COLUMN_PENDING_INST AS INTEGER) $strOperation'$strPendingInstalment' ;"

            Log.e("DBHANDLER","DBHANDLER  5582   "+q1)
            cursor = db.rawQuery(q1,null)
        }
        catch (e: SQLiteException) {
            return ArrayList()
        }
        var branchcode      : String
        var branchname      : String
        var cusname         : String
        var cusaddress      : String
        var mobilenumber    : String
        var email           : String
        var submodule       : String
        var fkaccountno     : String
        var loannumber      : String
        var startdate       : String
        var duedate         : String
        var period          : String
        var sanctionamount  : String
        var balance         : String
        var prndueamount    : String
        var pendinginst     : String
        var interest        : String
        var penalinterest   : String
        var totalexp        : String
        var taxamount       : String
        var totaldue        : String
        var typename        : String
        var typecode        : String
        var odstatus        : String
        var membernumb      : String

        if (cursor!!.moveToFirst()) {
            while (!cursor.isAfterLast){
                branchcode      = cursor.getString(cursor.getColumnIndex(COLUMN_BRANCH_CODE))
                branchname      = cursor.getString(cursor.getColumnIndex(COLUMN_BRANCH_NAME))
                cusname         = cursor.getString(cursor.getColumnIndex(COLUMN_CUSTOMER_NAME))
                cusaddress      = cursor.getString(cursor.getColumnIndex(COLUMN_CUS_ADDRESS))
                mobilenumber    = cursor.getString(cursor.getColumnIndex(COLUMN_MOB_NUMBER))
                email           = cursor.getString(cursor.getColumnIndex(COLUMN_EMAIL))
                submodule       = cursor.getString(cursor.getColumnIndex(COLUMN_SUB_MODULE))
                fkaccountno     = cursor.getString(cursor.getColumnIndex(COLUMN_FK_ACC_NO))
                loannumber      = cursor.getString(cursor.getColumnIndex(COLUMN_LOAN_NUMBER))
                startdate       = cursor.getString(cursor.getColumnIndex(COLUMN_START_DATE))
                duedate         = cursor.getString(cursor.getColumnIndex(COLUMN_DUE_DATE))
                period          = cursor.getString(cursor.getColumnIndex(COLUMN_PERIOD))
                sanctionamount  = cursor.getString(cursor.getColumnIndex(COLUMN_SANCTION_AMOUNT))
                balance         = cursor.getString(cursor.getColumnIndex(COLUMN_BALANCE))
                prndueamount    = cursor.getString(cursor.getColumnIndex(COLUMN_PRN_DUE_AMOUNT))
                pendinginst     = cursor.getString(cursor.getColumnIndex(COLUMN_PENDING_INST))
                interest        = cursor.getString(cursor.getColumnIndex(COLUMN_INTEREST))
                penalinterest   = cursor.getString(cursor.getColumnIndex(COLUMN_PENAL_INTEREST))
                totalexp        = cursor.getString(cursor.getColumnIndex(COLUMN_TOTAL_EXP))
                taxamount       = cursor.getString(cursor.getColumnIndex(COLUMN_TAX_AMOUNT))
                totaldue        = cursor.getString(cursor.getColumnIndex(COLUMN_TOTAL_DUE))
                typename        = cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_NAME))
                typecode        = cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_CODE))
                odstatus        = cursor.getString(cursor.getColumnIndex(COLUMN_OD_STATUS))
                membernumb      = cursor.getString(cursor.getColumnIndex(COLUMN_MEMBER_NUMB))
                users.add(AccountModel(branchcode, branchname, cusname, cusaddress, mobilenumber, email, submodule, fkaccountno, loannumber,
                    startdate, duedate, period, sanctionamount, balance, prndueamount, pendinginst, interest, penalinterest, totalexp, taxamount, totaldue,
                    typename,typecode,odstatus,membernumb))
                cursor.moveToNext()
            }
        }
        return users
    }

    fun getFitlerOnlyModule(strModule: String): ArrayList<AccountModel> {
        val users = ArrayList<AccountModel>()
        val db = writableDatabase
        var cursor: Cursor? = null
        try {
            val q1 = "Select * FROM $TABLE_NAME_OFFLINE WHERE $COLUMN_SUB_MODULE='$strModule';"
            cursor = db.rawQuery(q1,null)
        }
        catch (e: SQLiteException) {
            return ArrayList()
        }
        var branchcode      : String
        var branchname      : String
        var cusname         : String
        var cusaddress      : String
        var mobilenumber    : String
        var email           : String
        var submodule       : String
        var fkaccountno     : String
        var loannumber      : String
        var startdate       : String
        var duedate         : String
        var period          : String
        var sanctionamount  : String
        var balance         : String
        var prndueamount    : String
        var pendinginst     : String
        var interest        : String
        var penalinterest   : String
        var totalexp        : String
        var taxamount       : String
        var totaldue        : String
        var typename        : String
        var typecode        : String
        var odstatus        : String
        var membernumb      : String

        if (cursor!!.moveToFirst()) {
            while (!cursor.isAfterLast){
                branchcode      = cursor.getString(cursor.getColumnIndex(COLUMN_BRANCH_CODE))
                branchname      = cursor.getString(cursor.getColumnIndex(COLUMN_BRANCH_NAME))
                cusname         = cursor.getString(cursor.getColumnIndex(COLUMN_CUSTOMER_NAME))
                cusaddress      = cursor.getString(cursor.getColumnIndex(COLUMN_CUS_ADDRESS))
                mobilenumber    = cursor.getString(cursor.getColumnIndex(COLUMN_MOB_NUMBER))
                email           = cursor.getString(cursor.getColumnIndex(COLUMN_EMAIL))
                submodule       = cursor.getString(cursor.getColumnIndex(COLUMN_SUB_MODULE))
                fkaccountno     = cursor.getString(cursor.getColumnIndex(COLUMN_FK_ACC_NO))
                loannumber      = cursor.getString(cursor.getColumnIndex(COLUMN_LOAN_NUMBER))
                startdate       = cursor.getString(cursor.getColumnIndex(COLUMN_START_DATE))
                duedate         = cursor.getString(cursor.getColumnIndex(COLUMN_DUE_DATE))
                period          = cursor.getString(cursor.getColumnIndex(COLUMN_PERIOD))
                sanctionamount  = cursor.getString(cursor.getColumnIndex(COLUMN_SANCTION_AMOUNT))
                balance         = cursor.getString(cursor.getColumnIndex(COLUMN_BALANCE))
                prndueamount    = cursor.getString(cursor.getColumnIndex(COLUMN_PRN_DUE_AMOUNT))
                pendinginst     = cursor.getString(cursor.getColumnIndex(COLUMN_PENDING_INST))
                interest        = cursor.getString(cursor.getColumnIndex(COLUMN_INTEREST))
                penalinterest   = cursor.getString(cursor.getColumnIndex(COLUMN_PENAL_INTEREST))
                totalexp        = cursor.getString(cursor.getColumnIndex(COLUMN_TOTAL_EXP))
                taxamount       = cursor.getString(cursor.getColumnIndex(COLUMN_TAX_AMOUNT))
                totaldue        = cursor.getString(cursor.getColumnIndex(COLUMN_TOTAL_DUE))
                typename        = cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_NAME))
                typecode        = cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_CODE))
                odstatus        = cursor.getString(cursor.getColumnIndex(COLUMN_OD_STATUS))
                membernumb      = cursor.getString(cursor.getColumnIndex(COLUMN_MEMBER_NUMB))
                users.add(AccountModel(branchcode, branchname, cusname, cusaddress, mobilenumber, email, submodule, fkaccountno, loannumber,
                    startdate, duedate, period, sanctionamount, balance, prndueamount, pendinginst, interest, penalinterest, totalexp, taxamount, totaldue,
                    typename,typecode,odstatus,membernumb))
                cursor.moveToNext()
            }
        }
        return users
    }

    fun readSearchUsers(module: String,typeName: String,pendingInst: String,odStatus: String): ArrayList<AccountModel> {
        val users = ArrayList<AccountModel>()
        val db = writableDatabase
        var cursor: Cursor? = null
        try {
            cursor = db.rawQuery("select * from " + TABLE_NAME_OFFLINE +" WHERE " + COLUMN_SUB_MODULE +" = ? "
                    + "AND " + COLUMN_OD_STATUS+ " = CASE WHEN ? > 0 THEN ? ELSE "+ COLUMN_OD_STATUS + " END "
//                    + "AND " + COLUMN_OD_STATUS+ " = CASE WHEN ? > 0 THEN ? WHEN ? = 2 THEN "+ COLUMN_OD_STATUS + " ELSE "+ COLUMN_OD_STATUS + " END "


//            cursor = db.rawQuery("select * from " + TABLE_NAME_OFFLINE +" WHERE " + COLUMN_SUB_MODULE +" = ? "
//                    + "AND " + COLUMN_OD_STATUS+ " = CASE WHEN ? = 0 THEN ? ELSE "+ COLUMN_OD_STATUS + " END "
//                    + "AND " + COLUMN_OD_STATUS+ " = CASE WHEN ? = 1 THEN ? ELSE "+ COLUMN_OD_STATUS + " END "
//                    + "AND " + COLUMN_OD_STATUS+ " = CASE WHEN ? = 2 THEN "+ COLUMN_OD_STATUS + " ELSE "+ COLUMN_OD_STATUS + " END "

//                    + "AND CASE " + COLUMN_PENDING_INST + " WHEN ? > 0 THEN "+ COLUMN_PENDING_INST + " = ? ELSE " + COLUMN_PENDING_INST + " = "+ COLUMN_PENDING_INST + " END "
//                    + " AND CASE " + COLUMN_TYPE_NAME + " WHEN ? != null THEN "+ COLUMN_TYPE_NAME + " LIKE ? ELSE " + COLUMN_TYPE_NAME + " = "+ COLUMN_TYPE_NAME + " END "
//                ,arrayOf(module,pendingInst,pendingInst,typeName,typeName))
//                    CASE lkey WHEN lkey > 5 THEN
//                    lkey + 2
//                    ELSE
//                    lkey
//                    END
                ,arrayOf(module,odStatus,odStatus))
        }
        catch (e: SQLiteException) {
            return ArrayList()
        }
        var branchcode      : String
        var branchname      : String
        var cusname         : String
        var cusaddress      : String
        var mobilenumber    : String
        var email           : String
        var submodule       : String
        var fkaccountno     : String
        var loannumber      : String
        var startdate       : String
        var duedate         : String
        var period          : String
        var sanctionamount  : String
        var balance         : String
        var prndueamount    : String
        var pendinginst     : String
        var interest        : String
        var penalinterest   : String
        var totalexp        : String
        var taxamount       : String
        var totaldue        : String
        var typename        : String
        var typecode        : String
        var odstatus        : String
        var membernumb      : String

        if (cursor!!.moveToFirst()) {
            while (!cursor.isAfterLast){
                branchcode      = cursor.getString(cursor.getColumnIndex(COLUMN_BRANCH_CODE))
                branchname      = cursor.getString(cursor.getColumnIndex(COLUMN_BRANCH_NAME))
                cusname         = cursor.getString(cursor.getColumnIndex(COLUMN_CUSTOMER_NAME))
                cusaddress      = cursor.getString(cursor.getColumnIndex(COLUMN_CUS_ADDRESS))
                mobilenumber    = cursor.getString(cursor.getColumnIndex(COLUMN_MOB_NUMBER))
                email           = cursor.getString(cursor.getColumnIndex(COLUMN_EMAIL))
                submodule       = cursor.getString(cursor.getColumnIndex(COLUMN_SUB_MODULE))
                fkaccountno     = cursor.getString(cursor.getColumnIndex(COLUMN_FK_ACC_NO))
                loannumber      = cursor.getString(cursor.getColumnIndex(COLUMN_LOAN_NUMBER))
                startdate       = cursor.getString(cursor.getColumnIndex(COLUMN_START_DATE))
                duedate         = cursor.getString(cursor.getColumnIndex(COLUMN_DUE_DATE))
                period          = cursor.getString(cursor.getColumnIndex(COLUMN_PERIOD))
                sanctionamount  = cursor.getString(cursor.getColumnIndex(COLUMN_SANCTION_AMOUNT))
                balance         = cursor.getString(cursor.getColumnIndex(COLUMN_BALANCE))
                prndueamount    = cursor.getString(cursor.getColumnIndex(COLUMN_PRN_DUE_AMOUNT))
                pendinginst     = cursor.getString(cursor.getColumnIndex(COLUMN_PENDING_INST))
                interest        = cursor.getString(cursor.getColumnIndex(COLUMN_INTEREST))
                penalinterest   = cursor.getString(cursor.getColumnIndex(COLUMN_PENAL_INTEREST))
                totalexp        = cursor.getString(cursor.getColumnIndex(COLUMN_TOTAL_EXP))
                taxamount       = cursor.getString(cursor.getColumnIndex(COLUMN_TAX_AMOUNT))
                totaldue        = cursor.getString(cursor.getColumnIndex(COLUMN_TOTAL_DUE))
                typename        = cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_NAME))
                typecode        = cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_CODE))
                odstatus        = cursor.getString(cursor.getColumnIndex(COLUMN_OD_STATUS))
                membernumb      = cursor.getString(cursor.getColumnIndex(COLUMN_MEMBER_NUMB))
                users.add(AccountModel(branchcode, branchname, cusname, cusaddress, mobilenumber, email, submodule, fkaccountno, loannumber,
                    startdate, duedate, period, sanctionamount, balance, prndueamount, pendinginst, interest, penalinterest, totalexp, taxamount, totaldue,
                    typename, typecode, odstatus,membernumb))
                cursor.moveToNext()
            }
        }
        return users
    }

    companion object {
        val DATABASE_VERSION = 2
        val DATABASE_NAME = "FeedReader.db"
    }

    fun deleteOfflineData(): Boolean {
        val db = this.writableDatabase
        db.execSQL("DELETE FROM offlinetable")
        db.close()
        return true
    }


    fun deleteNoteHistoryData(): Boolean {
        val db = this.writableDatabase
        db.execSQL("DELETE FROM NoteHistorytable")
        db.close()
        return true
    }

    fun deleteSiteVisitData(): Boolean {
        val db = this.writableDatabase
        db.execSQL("DELETE FROM sitevisittable")
        db.close()
        return true
    }

    fun deleteArchSiteVisitData(): Boolean {
        val db = this.writableDatabase
        db.execSQL("DELETE FROM archsitevisittable")
        db.close()
        return true
    }

    @Throws(SQLiteConstraintException::class)
    fun insertCusSiteVisit(siteVisit: SiteVisitModel):Boolean {

        try {

            Log.e("DBHandler","INSERT    768  "
            +"\nCOLUMN_ACC_HOLDER_NAME          "+siteVisit.cusname
            +"\nCOLUMN_ACC_LOAN_NUMBER          "+siteVisit.loannumber
            +"\nCOLUMN_FK_OD_MON_USERS          "+siteVisit.fkodmonusers
            +"\nCOLUMN_TRANS_DATE               "+siteVisit.transdate
            +"\nCOLUMN_ACTION_SUB_MODULE        "+siteVisit.submodule
            +"\nCOLUMN_FK_ACCOUNT               "+siteVisit.fkaccount
            +"\nCOLUMN_REMARKS_BY_PARTY         "+siteVisit.remarksbyparty
            +"\nCOLUMN_REMARKS_BY_USER          "+siteVisit.remarksbyuser
            +"\nCOLUMN_NEXT_ACTION_DATE         "+siteVisit.nextactiondate
            +"\nCOLUMN_ACTION_MODE              "+siteVisit.actionmode
            +"\nCOLUMN_ACTION_REQ_NOTICE        "+siteVisit.actionreqnotice
            +"\nCOLUMN_ACTION_REQ_SITE_VISIT    "+siteVisit.actionreqsitevisit
            +"\nCOLUMN_ACTION_TIME              "+siteVisit.actiontime
            +"\nCOLUMN_ACTION_DURATION          "+siteVisit.actionduration
            +"\nCOLUMN_CALL_STATUS              "+siteVisit.callstatus
            +"\nCOLUMN_LANDMARK_IMG             "+siteVisit.landmarkimg
            +"\nCOLUMN_VOICE_NOTE               "+siteVisit.voicenote
            +"\nCOLUMN_ACCOUNT_RISK_TYPE        "+siteVisit.accountrisktype
            +"\nCOLUMN_COLLECTION_AMOUNT        "+siteVisit.collectionamount
            +"\nCOLUMN_CUS_LOC_LONGITUDE        "+siteVisit.cusloclongitude
            +"\nCOLUMN_CUS_LOC_LATITUDE         "+siteVisit.cusloclatitude
            +"\nCOLUMN_CUS_LOC_NAME             "+siteVisit.cuslocname
            +"\nCOLUMN_CUS_LOC_LANDMARK1        "+siteVisit.cusloclandmark1
            +"\nCOLUMN_CUS_LOC_LANDMARK2        "+siteVisit.cusloclandmark2
            +"\nCOLUMN_SEND_ACKNO               "+siteVisit.sendackno
            +"\nCOLUMN_CUSTOMER_MESSAGE         "+siteVisit.customermessage
            +"\nCOLUMN_SAVE_NOTE_PARTY          "+siteVisit.savenoteparty
            +"\nCOLUMN_SAVE_NOTE_USER           "+siteVisit.savenoteuser
            +"\nCOLUMN_REMARK_TYPE_PARTY        "+siteVisit.remarktypeparty
            +"\nCOLUMN_REMARK_TYPE_USER         "+siteVisit.remarktypeuser
            +"\nCOLUMN_REMARK_MODE              "+siteVisit.remarkmode)


            val db = writableDatabase
            val values = ContentValues()
            values.put(COLUMN_ACC_HOLDER_NAME,        siteVisit.cusname)
            values.put(COLUMN_ACC_LOAN_NUMBER,        siteVisit.loannumber)
            values.put(COLUMN_FK_OD_MON_USERS,        siteVisit.fkodmonusers)
            values.put(COLUMN_TRANS_DATE,             siteVisit.transdate)
            values.put(COLUMN_ACTION_SUB_MODULE,      siteVisit.submodule)
            values.put(COLUMN_FK_ACCOUNT,             siteVisit.fkaccount)
            values.put(COLUMN_REMARKS_BY_PARTY,       siteVisit.remarksbyparty)
            values.put(COLUMN_REMARKS_BY_USER,        siteVisit.remarksbyuser)
            values.put(COLUMN_NEXT_ACTION_DATE,       siteVisit.nextactiondate)
            values.put(COLUMN_ACTION_MODE,            siteVisit.actionmode)
            values.put(COLUMN_ACTION_REQ_NOTICE,      siteVisit.actionreqnotice)
            values.put(COLUMN_ACTION_REQ_SITE_VISIT,  siteVisit.actionreqsitevisit)
            values.put(COLUMN_ACTION_TIME,            siteVisit.actiontime)
            values.put(COLUMN_ACTION_DURATION,        siteVisit.actionduration)
            values.put(COLUMN_CALL_STATUS,            siteVisit.callstatus)
            values.put(COLUMN_LANDMARK_IMG,           siteVisit.landmarkimg)
            values.put(COLUMN_VOICE_NOTE,             siteVisit.voicenote)
            values.put(COLUMN_ACCOUNT_RISK_TYPE,      siteVisit.accountrisktype)
            values.put(COLUMN_COLLECTION_AMOUNT,      siteVisit.collectionamount)
            values.put(COLUMN_CUS_LOC_LONGITUDE,      siteVisit.cusloclongitude)
            values.put(COLUMN_CUS_LOC_LATITUDE,       siteVisit.cusloclatitude)
            values.put(COLUMN_CUS_LOC_NAME,           siteVisit.cuslocname)
            values.put(COLUMN_CUS_LOC_LANDMARK1,      siteVisit.cusloclandmark1)
            values.put(COLUMN_CUS_LOC_LANDMARK2,      siteVisit.cusloclandmark2)
            values.put(COLUMN_SEND_ACKNO,             siteVisit.sendackno)
            values.put(COLUMN_CUSTOMER_MESSAGE,       siteVisit.customermessage)
            values.put(COLUMN_SAVE_NOTE_PARTY,       siteVisit.savenoteuser)  //agent
            values.put(COLUMN_SAVE_NOTE_USER,        siteVisit.savenoteparty)  //customer
            values.put(COLUMN_REMARK_TYPE_PARTY,     siteVisit.remarktypeuser)
            values.put(COLUMN_REMARK_TYPE_USER,      siteVisit.remarktypeparty)
            values.put(COLUMN_REMARK_MODE,           siteVisit.remarkmode)

            val newRowId = db.insert(TABLE_NAME_SITE_VISIT,null,values)
            Log.e("DBHandler","Success    768  ")
            return true
        }catch (e :Exception){

            Log.e("DBHandler","Exception    768  "+e.toString())
            return false
        }

    }

    fun readAllData(): ArrayList<SiteVisitModel> {
        val users = ArrayList<SiteVisitModel>()
        val db = writableDatabase
        var cursor: Cursor? = null
        try {
            cursor = db.rawQuery("select * from " + TABLE_NAME_SITE_VISIT ,null)
        }
        catch (e: SQLiteException) {
            return ArrayList()
        }
        var cusname          : String
        var loannumber             : String
        var fkodmonusers          : String
        var transdate             : String
        var submodule             : String
        var fkaccount             : String
        var remarksbyparty        : String
        var remarksbyuser         : String
        var nextactiondate        : String
        var actionmode            : String
        var actionreqnotice       : String
        var actionreqsitevisit    : String
        var actiontime            : String
        var actionduration        : String
        var callstatus            : String
        var landmarkimg           : String
        var voicenote             : String
        var accountrisktype       : String
        var collectionamount      : String
        var cusloclongitude       : String
        var cusloclatitude        : String
        var cuslocname            : String
        var cusloclandmark1       : String
        var cusloclandmark2       : String
        var sendackno             : String
        var customermessage       : String
        var savenoteparty         : String
        var savenoteuser          : String
        var remarktypeparty       : String
        var remarktypeuser        : String
        var remarkmode            : String


        if (cursor!!.moveToFirst()) {
            while (!cursor.isAfterLast){
                cusname             = cursor.getString(cursor.getColumnIndex(COLUMN_ACC_HOLDER_NAME))
                loannumber          = cursor.getString(cursor.getColumnIndex(COLUMN_ACC_LOAN_NUMBER))
                fkodmonusers        = cursor.getString(cursor.getColumnIndex(COLUMN_FK_OD_MON_USERS))
                transdate           = cursor.getString(cursor.getColumnIndex(COLUMN_TRANS_DATE))
                submodule           = cursor.getString(cursor.getColumnIndex(COLUMN_ACTION_SUB_MODULE))
                fkaccount           = cursor.getString(cursor.getColumnIndex(COLUMN_FK_ACCOUNT))
                remarksbyparty      = cursor.getString(cursor.getColumnIndex(COLUMN_REMARKS_BY_PARTY))
                remarksbyuser       = cursor.getString(cursor.getColumnIndex(COLUMN_REMARKS_BY_USER))
                nextactiondate      = cursor.getString(cursor.getColumnIndex(COLUMN_NEXT_ACTION_DATE))
                actionmode          = cursor.getString(cursor.getColumnIndex(COLUMN_ACTION_MODE))
                actionreqnotice     = cursor.getString(cursor.getColumnIndex(COLUMN_ACTION_REQ_NOTICE))
                actionreqsitevisit  = cursor.getString(cursor.getColumnIndex(COLUMN_ACTION_REQ_SITE_VISIT))
                actiontime          = cursor.getString(cursor.getColumnIndex(COLUMN_ACTION_TIME))
                actionduration      = cursor.getString(cursor.getColumnIndex(COLUMN_ACTION_DURATION))
                callstatus          = cursor.getString(cursor.getColumnIndex(COLUMN_CALL_STATUS))
                landmarkimg         = cursor.getString(cursor.getColumnIndex(COLUMN_LANDMARK_IMG))
                voicenote           = cursor.getString(cursor.getColumnIndex(COLUMN_VOICE_NOTE))
                accountrisktype     = cursor.getString(cursor.getColumnIndex(COLUMN_ACCOUNT_RISK_TYPE))
                collectionamount    = cursor.getString(cursor.getColumnIndex(COLUMN_COLLECTION_AMOUNT))
                cusloclongitude     = cursor.getString(cursor.getColumnIndex(COLUMN_CUS_LOC_LONGITUDE))
                cusloclatitude      = cursor.getString(cursor.getColumnIndex(COLUMN_CUS_LOC_LATITUDE))
                cuslocname          = cursor.getString(cursor.getColumnIndex(COLUMN_CUS_LOC_NAME))
                cusloclandmark1     = cursor.getString(cursor.getColumnIndex(COLUMN_CUS_LOC_LANDMARK1))
                cusloclandmark2     = cursor.getString(cursor.getColumnIndex(COLUMN_CUS_LOC_LANDMARK2))
                sendackno           = cursor.getString(cursor.getColumnIndex(COLUMN_SEND_ACKNO))
                customermessage     = cursor.getString(cursor.getColumnIndex(COLUMN_CUSTOMER_MESSAGE))
                savenoteparty     = cursor.getString(cursor.getColumnIndex(COLUMN_SAVE_NOTE_PARTY))
                savenoteuser     = cursor.getString(cursor.getColumnIndex(COLUMN_SAVE_NOTE_USER))
                remarktypeparty     = cursor.getString(cursor.getColumnIndex(COLUMN_REMARK_TYPE_PARTY))
                remarktypeuser     = cursor.getString(cursor.getColumnIndex(COLUMN_REMARK_TYPE_USER))
                remarkmode     = cursor.getString(cursor.getColumnIndex(COLUMN_REMARK_MODE))



                users.add(SiteVisitModel(cusname, loannumber, fkodmonusers, transdate, submodule, fkaccount, remarksbyparty,
                    remarksbyuser, nextactiondate, actionmode, actionreqnotice, actionreqsitevisit, actiontime,
                    actionduration, callstatus, landmarkimg, voicenote, accountrisktype, collectionamount, cusloclongitude,
                    cusloclatitude, cuslocname, cusloclandmark1, cusloclandmark2,sendackno,customermessage,
                    savenoteparty,savenoteuser,remarktypeparty,remarktypeuser,remarkmode))
                cursor.moveToNext()
            }
        }
        return users
    }

    @Throws(SQLiteConstraintException::class)
    fun insertArchCusSiteVisit(siteVisit: SiteVisitModel):Boolean {
        val db = writableDatabase
        val values = ContentValues()
        values.put(COLUMN_ARCH_ACC_HOLDER_NAME,        siteVisit.cusname)
        values.put(COLUMN_ARCH_ACC_LOAN_NUMBER,        siteVisit.loannumber)
        values.put(COLUMN_ARCH_FK_OD_MON_USERS,        siteVisit.fkodmonusers)
        values.put(COLUMN_ARCH_TRANS_DATE,             siteVisit.transdate)
        values.put(COLUMN_ARCH_ACTION_SUB_MODULE,      siteVisit.submodule)
        values.put(COLUMN_ARCH_FK_ACCOUNT,             siteVisit.fkaccount)
        values.put(COLUMN_ARCH_REMARKS_BY_PARTY,       siteVisit.remarksbyparty)
        values.put(COLUMN_ARCH_REMARKS_BY_USER,        siteVisit.remarksbyuser)
        values.put(COLUMN_ARCH_NEXT_ACTION_DATE,       siteVisit.nextactiondate)
        values.put(COLUMN_ARCH_ACTION_MODE,            siteVisit.actionmode)
        values.put(COLUMN_ARCH_ACTION_REQ_NOTICE,      siteVisit.actionreqnotice)
        values.put(COLUMN_ARCH_ACTION_REQ_SITE_VISIT,  siteVisit.actionreqsitevisit)
        values.put(COLUMN_ARCH_ACTION_TIME,            siteVisit.actiontime)
        values.put(COLUMN_ARCH_ACTION_DURATION,        siteVisit.actionduration)
        values.put(COLUMN_ARCH_CALL_STATUS,            siteVisit.callstatus)
        values.put(COLUMN_ARCH_LANDMARK_IMG,           siteVisit.landmarkimg)
        values.put(COLUMN_ARCH_VOICE_NOTE,             siteVisit.voicenote)
        values.put(COLUMN_ARCH_ACCOUNT_RISK_TYPE,      siteVisit.accountrisktype)
        values.put(COLUMN_ARCH_COLLECTION_AMOUNT,      siteVisit.collectionamount)
        values.put(COLUMN_ARCH_CUS_LOC_LONGITUDE,      siteVisit.cusloclongitude)
        values.put(COLUMN_ARCH_CUS_LOC_LATITUDE,       siteVisit.cusloclatitude)
        values.put(COLUMN_ARCH_CUS_LOC_NAME,           siteVisit.cuslocname)
        values.put(COLUMN_ARCH_CUS_LOC_LANDMARK1,      siteVisit.cusloclandmark1)
        values.put(COLUMN_ARCH_CUS_LOC_LANDMARK2,      siteVisit.cusloclandmark2)
        values.put(COLUMN_ARCH_SEND_ACKNO,             siteVisit.sendackno)
        values.put(COLUMN_ARCH_CUSTOMER_MESSAGE,       siteVisit.customermessage)
        values.put(COLUMN_ARCH_SAVE_NOTE_USER,         siteVisit.savenoteuser)
        values.put(COLUMN_ARCH_SAVE_NOTE_PARTY,        siteVisit.savenoteparty)
        values.put(COLUMN_ARCH_REMARK_TYPE_USER,       siteVisit.remarktypeuser)
        values.put(COLUMN_ARCH_REMARK_TYPE_PARTY,      siteVisit.remarktypeparty)
        values.put(COLUMN_ARCH_REMARK_MODE,            siteVisit.remarkmode)



        val newRowId = db.insert(TABLE_NAME_ARCH_SITE_VISIT,null,values)
        return true
    }

    fun readAllArchData(): ArrayList<SiteVisitModel> {
        val users = ArrayList<SiteVisitModel>()
        val db = writableDatabase
        var cursor: Cursor? = null
        try {
            cursor = db.rawQuery("select * from " + TABLE_NAME_ARCH_SITE_VISIT ,null)
        }
        catch (e: SQLiteException) {
            return ArrayList()
        }
        var cusname          : String
        var loannumber             : String
        var fkodmonusers          : String
        var transdate             : String
        var submodule             : String
        var fkaccount             : String
        var remarksbyparty        : String
        var remarksbyuser         : String
        var nextactiondate        : String
        var actionmode            : String
        var actionreqnotice       : String
        var actionreqsitevisit    : String
        var actiontime            : String
        var actionduration        : String
        var callstatus            : String
        var landmarkimg           : String
        var voicenote             : String
        var accountrisktype       : String
        var collectionamount      : String
        var cusloclongitude       : String
        var cusloclatitude        : String
        var cuslocname            : String
        var cusloclandmark1       : String
        var cusloclandmark2       : String
        var sendackno             : String
        var customermessage       : String
        var savenoteparty         : String
        var savenoteuser          : String
        var remarktypeparty       : String
        var remarktypeuser        : String
        var remarkmode            : String

        if (cursor!!.moveToFirst()) {
            while (!cursor.isAfterLast){
                cusname             = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_ACC_HOLDER_NAME))
                loannumber          = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_ACC_LOAN_NUMBER))
                fkodmonusers        = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_FK_OD_MON_USERS))
                transdate           = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_TRANS_DATE))
                submodule           = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_ACTION_SUB_MODULE))
                fkaccount           = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_FK_ACCOUNT))
                remarksbyparty      = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_REMARKS_BY_PARTY))
                remarksbyuser       = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_REMARKS_BY_USER))
                nextactiondate      = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_NEXT_ACTION_DATE))
                actionmode          = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_ACTION_MODE))
                actionreqnotice     = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_ACTION_REQ_NOTICE))
                actionreqsitevisit  = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_ACTION_REQ_SITE_VISIT))
                actiontime          = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_ACTION_TIME))
                actionduration      = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_ACTION_DURATION))
                callstatus          = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_CALL_STATUS))
                landmarkimg         = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_LANDMARK_IMG))
                voicenote           = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_VOICE_NOTE))
                accountrisktype     = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_ACCOUNT_RISK_TYPE))
                collectionamount    = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_COLLECTION_AMOUNT))
                cusloclongitude     = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_CUS_LOC_LONGITUDE))
                cusloclatitude      = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_CUS_LOC_LATITUDE))
                cuslocname          = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_CUS_LOC_NAME))
                cusloclandmark1     = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_CUS_LOC_LANDMARK1))
                cusloclandmark2     = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_CUS_LOC_LANDMARK2))
                sendackno           = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_SEND_ACKNO))
                customermessage     = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_CUSTOMER_MESSAGE))
                savenoteparty     = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_SAVE_NOTE_PARTY))
                savenoteuser     = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_SAVE_NOTE_USER))
                remarktypeparty     = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_REMARK_TYPE_PARTY))
                remarktypeuser     = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_REMARK_TYPE_USER))
                remarkmode     = cursor.getString(cursor.getColumnIndex(COLUMN_ARCH_REMARK_MODE))

                users.add(SiteVisitModel(cusname, loannumber, fkodmonusers, transdate, submodule, fkaccount, remarksbyparty,
                    remarksbyuser, nextactiondate, actionmode, actionreqnotice, actionreqsitevisit, actiontime,
                    actionduration, callstatus, landmarkimg, voicenote, accountrisktype, collectionamount, cusloclongitude,
                    cusloclatitude, cuslocname, cusloclandmark1, cusloclandmark2,sendackno,customermessage,
                    savenoteparty,savenoteuser,remarktypeparty,remarktypeuser,remarkmode))
                cursor.moveToNext()
            }
        }
        return users
    }

    fun select(tableName: String): Cursor {
        val db = this.writableDatabase
        return db.rawQuery("SELECT * FROM '$tableName'", null)
    }

}
